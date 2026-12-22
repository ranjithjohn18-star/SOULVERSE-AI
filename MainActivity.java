package com.soulverse.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, messages;
    EditText input;
    TextView selectedName;
    String character = "Maya";
    String mode = "Friend";
    final Map<String, ArrayList<String>> histories = new HashMap<>();
    final String[] characters = {"Maya · Friend", "Arjun · Gangster", "Ira · Fantasy", "Raven · Horror", "Nila · Romance", "Detective Vikram", "Kavi · Comedy", "Master · Mentor"};
    int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        showHome();
    }
    TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    void base(String title) {
        root = column(); root.setBackgroundColor(Color.rgb(13,16,31));
        root.setPadding(dp(18), dp(18), dp(18), dp(12));
        setContentView(root);
        TextView h = text(title, 25, Color.WHITE, true); h.setPadding(0,0,0,dp(8)); root.addView(h);
    }
    Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false);
        b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(93,76,190)));
        return b;
    }
    void showHome() {
        base("SOULVERSE AI");
        root.addView(text("Choose a world. Start a conversation.", 15, Color.LTGRAY, false));
        TextView note = text("Offline app shell • AI model not connected yet", 12, Color.rgb(255,205,120), false);
        note.setPadding(0,dp(10),0,dp(14)); root.addView(note);
        ScrollView sc = new ScrollView(this); LinearLayout list = column();
        for (String c : characters) {
            Button b = button(c + "   ›");
            b.setGravity(Gravity.CENTER_VERTICAL); b.setPadding(dp(14),0,dp(8),0);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(58)); p.bottomMargin=dp(9);
            list.addView(b,p);
            b.setOnClickListener(v -> { character=c.split(" · ")[0]; mode=c.contains("·")?c.split("·")[1].trim():"Detective"; showChat(); });
        }
        sc.addView(list); root.addView(sc, new LinearLayout.LayoutParams(-1,0,1));
        root.addView(text("Your chats are stored on this phone in this app session.", 12, Color.GRAY, false));
    }
    void showChat() {
        base("←  " + character);
        root.getChildAt(0).setOnClickListener(v -> showHome());
        Spinner spinner = new Spinner(this);
        String[] modes={"Friend","Romance","Horror","Gangster","Fantasy","Detective","Comedy","Mentor"};
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, modes);
        spinner.setAdapter(ad);
        int idx=Arrays.asList(modes).indexOf(mode); spinner.setSelection(Math.max(0,idx));
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onItemSelected(android.widget.AdapterView<?> p, View v,int pos,long id){ mode=modes[pos]; }
            public void onNothingSelected(android.widget.AdapterView<?> p){}
        });
        root.addView(text("Change personality anytime", 12, Color.LTGRAY, false));
        root.addView(spinner);
        messages=column(); messages.setPadding(0,dp(12),0,dp(12));
        ScrollView sc=new ScrollView(this); sc.addView(messages);
        root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        ArrayList<String> hist=histories.computeIfAbsent(character,k->new ArrayList<>());
        if(hist.isEmpty()) addMessage("SOULVERSE", "Hey! I'm "+character+". Pick a mood and let's talk.");
        else for(String m:hist){ String[] a=m.split("\\|",2); addBubble(a[0],a.length>1?a[1]:""); }
        LinearLayout bar=new LinearLayout(this); bar.setOrientation(LinearLayout.HORIZONTAL);
        input=new EditText(this); input.setSingleLine(true); input.setHint("Message...");
        input.setTextColor(Color.WHITE); input.setHintTextColor(Color.GRAY);
        input.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.GRAY));
        bar.addView(input,new LinearLayout.LayoutParams(0,dp(52),1));
        Button send=button("Send"); bar.addView(send);
        send.setOnClickListener(v->sendMessage());
        root.addView(bar);
    }
    void addBubble(String who,String msg) {
        TextView t=text(who+": "+msg,15,Color.WHITE,false); t.setPadding(dp(12),dp(9),dp(12),dp(9));
        t.setBackgroundColor(who.equals("You")?Color.rgb(54,48,100):Color.rgb(34,39,59));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(8); messages.addView(t,p);
    }
    void addMessage(String who,String msg) {
        addBubble(who,msg);
        histories.computeIfAbsent(character,k->new ArrayList<>()).add(who+"|"+msg);
    }
    void sendMessage() {
        String msg=input.getText().toString().trim(); if(msg.isEmpty()) return;
        input.setText(""); addMessage("You",msg);
        String reply = "I hear you. Tell me a little more — what happened?";
        String low=msg.toLowerCase(Locale.ROOT);
        if(low.contains("hello")||low.contains("hi")||low.contains("வணக்கம்")) reply="Hey! 😊 I'm here. What's on your mind?";
        else if(mode.equals("Horror")) reply="The room goes silent... Did you hear that sound behind you? Tell me what you do next.";
        else if(mode.equals("Gangster")) reply="Relax. Keep your head clear. Tell me the situation, we'll handle the story.";
        else if(mode.equals("Romance")) reply="Aww... I'm listening. Tell me what's in your heart. ❤️";
        else if(mode.equals("Comedy")) reply="Dei, scene interesting-ah pogudhe! 😂 Appuram enna aachu?";
        else if(mode.equals("Mentor")) reply="Let's break it into small steps. What's the first thing you want to solve?";
        else if(low.contains("sad")||low.contains("கவலை")) reply="I'm here with you. Want to tell me what's making you feel this way?";
        addMessage(character,reply);
        ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);
    }
}
