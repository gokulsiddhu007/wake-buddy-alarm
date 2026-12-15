package com.gokulcharan.wakebuddy
import android.Manifest
import android.app.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.*
class MainActivity:AppCompatActivity(){
    override fun onCreate(b:Bundle?){
        super.onCreate(b)
        val perms=mutableListOf(Manifest.permission.SEND_SMS)
        if(Build.VERSION.SDK_INT>=33) perms.add(Manifest.permission.POST_NOTIFICATIONS)
        ActivityCompat.requestPermissions(this,perms.toTypedArray(),1)
        val root=ScrollView(this); val col=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(40,40,40,40)}
        root.addView(col)
        fun title(t:String,s:Float=26f)=TextView(this).apply{text=t;textSize=s;setPadding(0,16,0,8)}
        fun field(hint:String,key:String,type:Int=android.text.InputType.TYPE_CLASS_TEXT):EditText{
            val e=EditText(this).apply{this.hint=hint;inputType=type;setText(Prefs.get(this@MainActivity,key))}
            col.addView(e); return e
        }
        col.addView(title("⏰ Wake Buddy Alarm",32f))
        col.addView(TextView(this).apply{text="If you ignore the alarm, your friend gets an SMS alert automatically."})
        val myName=field("Your name","myName")
        val friendName=field("Friend name","friendName")
        val friendNumber=field("Friend mobile (+9715... or +91...)","friendNumber",android.text.InputType.TYPE_CLASS_PHONE)
        val wait=field("Alert friend after (minutes ignored)","waitMinText",android.text.InputType.TYPE_CLASS_NUMBER)
        val snooze=field("Snooze minutes","snoozeMinText",android.text.InputType.TYPE_CLASS_NUMBER)
        if(wait.text.isEmpty()) wait.setText("5"); if(snooze.text.isEmpty()) snooze.setText("5")
        val status=TextView(this).apply{setPadding(0,20,0,20);textSize=16f}
        fun refresh(){ val t=Prefs.getLong(this,"triggerAt"); status.text=if(t>System.currentTimeMillis()) "Alarm set: "+SimpleDateFormat("EEE dd MMM, hh:mm a",Locale.getDefault()).format(Date(t)) else "No alarm set" }
        col.addView(Button(this).apply{text="Pick alarm time & set";textSize=18f;setOnClickListener{
            Prefs.put(this@MainActivity,"myName",myName.text.toString().ifBlank{"I"})
            Prefs.put(this@MainActivity,"friendName",friendName.text.toString().ifBlank{"my friend"})
            Prefs.put(this@MainActivity,"friendNumber",friendNumber.text.toString().trim())
            Prefs.putInt(this@MainActivity,"waitMin",wait.text.toString().toIntOrNull()?:5)
            Prefs.putInt(this@MainActivity,"snoozeMin",snooze.text.toString().toIntOrNull()?:5)
            if(friendNumber.text.isBlank()){ Toast.makeText(this@MainActivity,"Enter friend mobile number first",Toast.LENGTH_LONG).show(); return@setOnClickListener }
            val now=Calendar.getInstance()
            TimePickerDialog(this@MainActivity,{_,h,m->
                val cal=Calendar.getInstance().apply{set(Calendar.HOUR_OF_DAY,h);set(Calendar.MINUTE,m);set(Calendar.SECOND,0)}
                if(cal.timeInMillis<=System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR,1)
                AlarmScheduler.schedule(this@MainActivity,cal.timeInMillis); refresh()
                Toast.makeText(this@MainActivity,"Alarm set. Friend alerts if ignored.",Toast.LENGTH_LONG).show()
            },now.get(Calendar.HOUR_OF_DAY),now.get(Calendar.MINUTE),false).show()
        }})
        col.addView(Button(this).apply{text="Test alarm in 1 minute";setOnClickListener{
            Prefs.put(this@MainActivity,"myName",myName.text.toString().ifBlank{"I"})
            Prefs.put(this@MainActivity,"friendName",friendName.text.toString().ifBlank{"my friend"})
            Prefs.put(this@MainActivity,"friendNumber",friendNumber.text.toString().trim())
            Prefs.putInt(this@MainActivity,"waitMin",wait.text.toString().toIntOrNull()?:5)
            Prefs.putInt(this@MainActivity,"snoozeMin",snooze.text.toString().toIntOrNull()?:5)
            AlarmScheduler.schedule(this@MainActivity,System.currentTimeMillis()+60_000L); refresh()
        }})
        col.addView(Button(this).apply{text="Cancel alarm";setOnClickListener{ AlarmScheduler.cancelAlarm(this@MainActivity); refresh() }})
        col.addView(status)
        col.addView(TextView(this).apply{text="Permissions needed: SMS (to alert friend), Notifications, Alarms & reminders. Friend number stays only on this phone."})
        setContentView(root); refresh()
    }
}
