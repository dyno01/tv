package com.lumora.core

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.widget.ImageView
import java.net.URL
import java.util.concurrent.*

object Artwork {
 private val cache=object:LruCache<String,Bitmap>(16*1024*1024){override fun sizeOf(key:String,value:Bitmap)=value.byteCount}
 private val pool=ThreadPoolExecutor(2,2,0,TimeUnit.SECONDS,ArrayBlockingQueue<Runnable>(48),ThreadPoolExecutor.DiscardOldestPolicy())
 fun load(view:ImageView,url:String,width:Int=640){
  view.tag=url
  if(!url.startsWith("https://")){view.setImageDrawable(null);return}
  val key="$width:$url"
  cache.get(key)?.let{view.setImageBitmap(it);return}
  view.setImageDrawable(null)
  pool.execute { runCatching {
   val c=URL(url).openConnection() as javax.net.ssl.HttpsURLConnection
   c.connectTimeout=5000;c.readTimeout=5000;c.instanceFollowRedirects=false
   val bytes=try { require(c.responseCode==200); c.inputStream.use{input->val out=java.io.ByteArrayOutputStream();val b=ByteArray(8192);while(true){val n=input.read(b);if(n<0)break;require(out.size()+n<=5_000_000);out.write(b,0,n)};out.toByteArray()} } finally{c.disconnect()}
   val opts=BitmapFactory.Options().apply{inJustDecodeBounds=true};BitmapFactory.decodeByteArray(bytes,0,bytes.size,opts)
   var sample=1;while(maxOf(opts.outWidth,opts.outHeight)/sample>width*2)sample*=2
   val bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.size,BitmapFactory.Options().apply{inSampleSize=sample;inPreferredConfig=Bitmap.Config.RGB_565})?:return@runCatching
   cache.put(key,bitmap);view.post{if(view.tag==url)view.setImageBitmap(bitmap)}
  } }
 }
}
