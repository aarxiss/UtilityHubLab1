package com.example.utilityhub;
import android.content.*; import android.os.Build; import android.util.Base64; import java.security.*; import javax.crypto.*; import javax.crypto.spec.*; import android.security.keystore.*;
public final class VaultSecurity {
 static final String PREF="vault_prefs"; static boolean unlocked=false; private static final String ALIAS="utility_hub_vault_key";
 static boolean configured(Context c){return c.getSharedPreferences(PREF,0).contains("security_method");}
 static String method(Context c){return c.getSharedPreferences(PREF,0).getString("security_method","");}
 static void setMethod(Context c,String m){c.getSharedPreferences(PREF,0).edit().putString("security_method",m).apply();}
 static void lock(){unlocked=false;} static void unlock(){unlocked=true;}
 static void setPin(Context c,String pin)throws Exception{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);String alg=Build.VERSION.SDK_INT>=26?"PBKDF2WithHmacSHA256":"PBKDF2WithHmacSHA1";byte[] h=derive(pin,salt,alg);c.getSharedPreferences(PREF,0).edit().putString("salt",Base64.encodeToString(salt,2)).putString("hash",Base64.encodeToString(h,2)).putString("kdf",alg).apply();}
 static boolean checkPin(Context c,String pin)throws Exception{var p=c.getSharedPreferences(PREF,0);byte[] s=Base64.decode(p.getString("salt",""),2), expected=Base64.decode(p.getString("hash",""),2), actual=derive(pin,s,p.getString("kdf","PBKDF2WithHmacSHA1"));return MessageDigest.isEqual(expected,actual);}
 private static byte[] derive(String pin,byte[] salt,String alg)throws Exception{PBEKeySpec spec=new PBEKeySpec(pin.toCharArray(),salt,120000,256);try{return SecretKeyFactory.getInstance(alg).generateSecret(spec).getEncoded();}finally{spec.clearPassword();}}
 private static SecretKey key()throws Exception{KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);if(ks.containsAlias(ALIAS))return ((KeyStore.SecretKeyEntry)ks.getEntry(ALIAS,null)).getSecretKey();KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setRandomizedEncryptionRequired(true).build());return g.generateKey();}
 static String encrypt(String plain)throws Exception{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());return Base64.encodeToString(c.getIV(),2)+":"+Base64.encodeToString(c.doFinal(plain.getBytes("UTF-8")),2);}
 static String decrypt(String data)throws Exception{String[] a=data.split(":",2);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(a[0],2)));return new String(c.doFinal(Base64.decode(a[1],2)),"UTF-8");}
}
