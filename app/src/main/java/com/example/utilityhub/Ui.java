package com.example.utilityhub;
import android.app.*;import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.view.*;import android.widget.*;
final class Ui {
 static final int INK=Color.rgb(21,35,57),BLUE=Color.rgb(36,99,235),BG=Color.rgb(246,248,252),MUTED=Color.rgb(100,116,139);
 static LinearLayout root(Activity a,String title){LinearLayout r=new LinearLayout(a);r.setOrientation(1);r.setPadding(22,20,22,20);r.setBackgroundColor(Color.TRANSPARENT);TextView h=text(a,title,26,true);h.setTextColor(INK);r.addView(h,matchWrap());return r;}
 static TextView text(Activity a,String s,int size,boolean bold){TextView t=new TextView(a);t.setText(s);t.setTextSize(size);t.setTextColor(INK);if(bold)t.setTypeface(null,Typeface.BOLD);t.setPadding(0,8,0,8);return t;}
 static EditText input(Activity a,String hint,int type){EditText e=new EditText(a);e.setSingleLine(true);e.setHint(hint);e.setInputType(type);e.setTextSize(16);return e;}
 static Button button(Activity a,String label){Button b=new Button(a);b.setText(label);b.setAllCaps(false);return b;}
 static LinearLayout.LayoutParams matchWrap(){return new LinearLayout.LayoutParams(-1,-2);} static LinearLayout.LayoutParams weighted(){return new LinearLayout.LayoutParams(0,-2,1);}
 static void space(LinearLayout l,Activity a,int h){View v=new View(a);l.addView(v,new LinearLayout.LayoutParams(1,h));}
 static void toast(Activity a,String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
}
