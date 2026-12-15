package com.gokulcharan.wakebuddy
import android.content.Context
object Prefs {
    fun s(c:Context)=c.getSharedPreferences("wakebuddy",Context.MODE_PRIVATE)
    fun get(c:Context,k:String,d:String="")=s(c).getString(k,d)?:d
    fun put(c:Context,k:String,v:String)=s(c).edit().putString(k,v).apply()
    fun getInt(c:Context,k:String,d:Int)=s(c).getInt(k,d)
    fun putInt(c:Context,k:String,v:Int)=s(c).edit().putInt(k,v).apply()
    fun getLong(c:Context,k:String,d:Long=0)=s(c).getLong(k,d)
    fun putLong(c:Context,k:String,v:Long)=s(c).edit().putLong(k,v).apply()
}
