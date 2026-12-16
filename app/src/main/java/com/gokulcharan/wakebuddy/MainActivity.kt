package com.gokulcharan.wakebuddy
import android.Manifest
import android.app.*
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.*
class MainActivity:Activity(){
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    override fun onCreate(b:Bundle?){
        super.onCreate(b)
        val perms=mutableListOf(Manifest.permission.SEND_SMS)
        if(Build.VERSION.SDK_INT>=33) perms.add(Manifest.permission.POST_NOTIFICATIONS)
        ActivityCompat.requestPermissions(this,perms.toTypedArray(),1)
        val root=ScrollView(this).apply{setBackgroundResource(R.drawable.bg_gradient)}
        val col=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(22),dp(34),dp(22),dp(34))}
        root.addView(col)
        fun text(t:String,size:Float,color:Int,bold:Boolean=false)=TextView(this).apply{
            text=t;textSize=size;setTextColor(color);if(bold)typeface=Typeface.DEFAULT_BOLD }
        col.addView(text("⏰",44f,Color.WHITE).apply{gravity=Gravity.CENTER})
        col.addView(text("Wake Buddy",34f,Color.WHITE,true).apply{gravity=Gravity.CENTER})
        col.addView(text("ALARM  •  FRIEND ALERT",12f,Color.parseColor("#7DD3FC"),true).apply{gravity=Gravity.CENTER;setPadding(0,dp(4),0,dp(10))})
        col.addView(text("If you ignore the alarm, your friend gets an SMS alert automatically.",15f,Color.parseColor("#CBD5E1")).apply{gravity=Gravity.CENTER;setPadding(dp(12),0,dp(12),dp(22))})
        val card=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundResource(R.drawable.bg_card);setPadding(dp(20),dp(20),dp(20),dp(20))}
        col.addView(card)
        fun label(t:String){card.addView(text(t,13f,Color.parseColor("#93C5FD"),true).apply{setPadding(0,dp(12),0,dp(6))})}
        fun field(hint:String,key:String,type:Int=android.text.InputType.TYPE_CLASS_TEXT):EditText{
            val e=EditText(this).apply{this.hint=hint;setHintTextColor(Color.parseColor("#64748B"));setTextColor(Color.WHITE);textSize=17f;inputType=type;setBackgroundResource(R.drawable.bg_input);setPadding(dp(16),dp(14),dp(16),dp(14));setText(Prefs.get(this@MainActivity,key))}
            card.addView(e);return e }
        label("YOUR NAME"); val myName=field("e.g. Gokul","myName")
        label("FRIEND NAME"); val friendName=field("Who should we alert?","friendName")
        label("FRIEND MOBILE"); val friendNumber=field("+9715... or +91...","friendNumber",android.text.InputType.TYPE_CLASS_PHONE)
        val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
        card.addView(row)
        fun smallField(parent:LinearLayout,lab:String,hint:String,key:String):EditText{
            val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;layoutParams=LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f).apply{setMargins(0,0,dp(6),0)}}
            box.addView(text(lab,13f,Color.parseColor("#93C5FD"),true).apply{setPadding(0,dp(12),0,dp(6))})
            val e=EditText(this).apply{this.hint=hint;setHintTextColor(Color.parseColor("#64748B"));setTextColor(Color.WHITE);textSize=17f;inputType=android.text.InputType.TYPE_CLASS_NUMBER;setBackgroundResource(R.drawable.bg_input);setPadding(dp(16),dp(14),dp(16),dp(14));setText(Prefs.get(this@MainActivity,key))}
            box.addView(e);parent.addView(box);return e }
        val wait=smallField(row,"ALERT AFTER (MIN)","5","waitMinText")
        val snooze=smallField(row,"SNOOZE (MIN)","5","snoozeMinText")
        if(wait.text.isEmpty())wait.setText("5"); if(snooze.text.isEmpty())snooze.setText("5")
        fun save():Boolean{
            Prefs.put(this,"myName",myName.text.toString().ifBlank{"I"})
            Prefs.put(this,"friendName",friendName.text.toString().ifBlank{"my friend"})
            Prefs.put(this,"friendNumber",friendNumber.text.toString().trim())
            Prefs.putInt(this,"waitMin",wait.text.toString().toIntOrNull()?:5)
            Prefs.putInt(this,"snoozeMin",snooze.text.toString().toIntOrNull()?:5)
            if(friendNumber.text.isBlank()){Toast.makeText(this,"Enter friend mobile number first",Toast.LENGTH_LONG).show();return false}
            return true }
        fun bigButton(t:String,bg:Int,top:Int):Button{
            val btn=Button(this).apply{text=t;textSize=17f;setTextColor(Color.WHITE);typeface=Typeface.DEFAULT_BOLD;setBackgroundResource(bg);setPadding(0,dp(16),0,dp(16));layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT).apply{setMargins(0,dp(top),0,0)}}
            col.addView(btn);return btn }
        val status=text("",16f,Color.parseColor("#A7F3D0"),true).apply{gravity=Gravity.CENTER;setPadding(0,dp(20),0,dp(6))}
        fun refresh(){val t=Prefs.getLong(this,"triggerAt");status.text=if(t>System.currentTimeMillis())"🔔  Alarm set: "+SimpleDateFormat("EEE dd MMM, hh:mm a",Locale.getDefault()).format(Date(t)) else "No alarm set"}
        bigButton("🕐   Pick alarm time & set",R.drawable.btn_primary,22).setOnClickListener{
            if(!save())return@setOnClickListener
            val now=Calendar.getInstance()
            TimePickerDialog(this,{_,h,m->
                val cal=Calendar.getInstance().apply{set(Calendar.HOUR_OF_DAY,h);set(Calendar.MINUTE,m);set(Calendar.SECOND,0)}
                if(cal.timeInMillis<=System.currentTimeMillis())cal.add(Calendar.DAY_OF_YEAR,1)
                AlarmScheduler.schedule(this,cal.timeInMillis);refresh()
                Toast.makeText(this,"Alarm set. Friend alerts if ignored.",Toast.LENGTH_LONG).show()
            },now.get(Calendar.HOUR_OF_DAY),now.get(Calendar.MINUTE),false).show() }
        bigButton("▶   Test alarm in 1 minute",R.drawable.btn_success,12).setOnClickListener{
            if(!save())return@setOnClickListener
            AlarmScheduler.schedule(this,System.currentTimeMillis()+60_000L);refresh() }
        bigButton("✕   Cancel alarm",R.drawable.btn_danger,12).setOnClickListener{AlarmScheduler.cancelAlarm(this);refresh()}
        col.addView(status)
        col.addView(text("Permissions: SMS • Notifications • Alarms & reminders\nFriend number stays only on this phone.",13f,Color.parseColor("#94A3B8")).apply{gravity=Gravity.CENTER;setPadding(0,dp(8),0,0)})
        setContentView(root);refresh()
    }
}
