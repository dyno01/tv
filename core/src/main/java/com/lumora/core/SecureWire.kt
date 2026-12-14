package com.lumora.core

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Local pairing uses a random 128-bit secret displayed by TV, never sent on wire. */
class SecureWire(secret:String,challenge:String,private val sending:String,private val receiving:String){
 private val key=SecretKeySpec(Mac.getInstance("HmacSHA256").run{init(SecretKeySpec(decode(secret),"HmacSHA256"));doFinal(challenge.toByteArray(Charsets.UTF_8))},"AES")
 private var tx=0L;private var rx=0L
 private fun nonce(direction:String,n:Long)=java.nio.ByteBuffer.allocate(12).putInt(if(direction=="phone")1 else 2).putLong(n).array()
 fun seal(text:String):String{val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key,GCMParameterSpec(128,nonce(sending,tx++)));return encode(c.doFinal(text.toByteArray(Charsets.UTF_8)))}
 fun open(line:String):String{val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key,GCMParameterSpec(128,nonce(receiving,rx)));val result=c.doFinal(decode(line)).toString(Charsets.UTF_8);rx++;return result}
 companion object {fun encode(b:ByteArray)=Base64.encodeToString(b,Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING);fun decode(s:String)=Base64.decode(s,Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING);fun random()=encode(ByteArray(16).also{SecureRandom().nextBytes(it)})}
}
