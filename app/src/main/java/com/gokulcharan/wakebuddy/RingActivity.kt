package com.gokulcharan.wakebuddy
import android.app.Activity
import android.media.*
import android.os.*
import android.view.*
import android.widget.*
class RingActivity:Activity(){
    private var player:MediaPlayer?=null
    override fun onCreate(b:Bundle?){
        super.onCreate(b)
        if(Build.VERSION.SDK_INT>=27){ setShowWhenLocked(true); setTurnScreenOn(true) }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        Prefs.put(this,"ringing","1")
        val wait=Prefs.getInt(this,"waitMin",5); val snoozeMin=Prefs.getInt(this,"snoozeMin",5)
        val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(48,48,48,48);setBackgroundColor(0xFF0B1220.toInt())}
        root.addView(TextView(this).apply{text="⏰ Wake up!";textSize=42f;setTextColor(0xFFFFFFFF.toInt());gravity=Gravity.CENTER})
        root.addView(TextView(this).apply{text="If you don't snooze or switch off in $wait min, your friend gets an SMS alert.";textSize=17f;setTextColor(0xFFCBD5E1.toInt());gravity=Gravity.CENTER;setPadding(0,24,0,40)})
        root.addView(Button(this).apply{text="Snooze $snoozeMin min";textSize=20f;setOnClickListener{
            stopAll(); AlarmScheduler.cancelEscalation(this@RingActivity)
            AlarmScheduler.schedule(this@RingActivity,System.currentTimeMillis()+snoozeMin*60_000L); finish() }})
        root.addView(Button(this).apply{text="I'm awake — Off";textSize=20f;setOnClickListener{
            stopAll(); AlarmScheduler.cancelEscalation(this@RingActivity); Prefs.putLong(this@RingActivity,"triggerAt",0); finish() }})
        setContentView(root)
        try{
            val uri=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)?:RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            player=MediaPlayer().apply{setDataSource(this@RingActivity,uri);setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());isLooping=true;prepare();start()}
        }catch(e:Exception){}
        val vib=getSystemService(Vibrator::class.java)
        vib?.vibrate(VibrationEffect.createWaveform(longArrayOf(0,600,400,600),0))
    }
    private fun stopAll(){ Prefs.put(this,"ringing","0"); try{player?.stop();player?.release()}catch(e:Exception){}; getSystemService(Vibrator::class.java)?.cancel() }
    override fun onDestroy(){ super.onDestroy() }
}
