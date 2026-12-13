package com.example.utilityhub;
import android.content.*;import org.json.*;import java.util.*;
public class PasswordStore{
 private final SharedPreferences p; public PasswordStore(Context c){p=c.getSharedPreferences("vault_data",0);}
 public ArrayList<PasswordItem> load(){ArrayList<PasswordItem> out=new ArrayList<>();try{JSONArray a=new JSONArray(p.getString("items","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);out.add(new PasswordItem(o.getString("id"),o.optString("service"),o.optString("login"),o.getString("password"),o.optString("note")));}}catch(Exception ignored){}return out;}
 public void save(List<PasswordItem> items){JSONArray a=new JSONArray();try{for(PasswordItem x:items){JSONObject o=new JSONObject();o.put("id",x.id);o.put("service",x.service);o.put("login",x.login);o.put("password",x.encryptedPassword);o.put("note",x.note);a.put(o);}}catch(Exception ignored){}p.edit().putString("items",a.toString()).apply();}
}
