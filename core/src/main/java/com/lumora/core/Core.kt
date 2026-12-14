package com.lumora.core

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.*
import org.json.*
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors
import javax.net.ssl.HttpsURLConnection

object UI {
 val bg=Color.rgb(9,14,19); val panel=Color.rgb(28,39,47); val accent=Color.rgb(174,229,236)
 fun dp(c:Context,n:Int)=(n*c.resources.displayMetrics.density).toInt()
 fun shape(color:Int,r:Float=18f,stroke:Int=Color.TRANSPARENT)=GradientDrawable().apply { setColor(color); cornerRadius=r; setStroke(2,stroke) }
 fun label(c:Context,s:String,size:Float=18f)=TextView(c).apply { text=s; textSize=size; setTextColor(Color.WHITE); setPadding(dp(c,8),dp(c,4),dp(c,8),dp(c,4)) }
 fun button(c:Context,s:String,action:()->Unit)=Button(c).apply { text=s; isAllCaps=false; textSize=16f; setTextColor(Color.WHITE); background=shape(panel); isFocusable=true; setOnFocusChangeListener { v,f -> v.background=shape(if(f) Color.rgb(48,82,96) else panel,20f,if(f) accent else Color.TRANSPARENT); v.animate().scaleX(if(f)1.035f else 1f).scaleY(if(f)1.035f else 1f).setDuration(120).start() }; setOnClickListener { performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP); action() } }
 fun col(c:Context)=LinearLayout(c).apply { orientation=LinearLayout.VERTICAL }
 fun row(c:Context)=LinearLayout(c).apply { orientation=LinearLayout.HORIZONTAL }
}
object Net {
 val io=Executors.newFixedThreadPool(3)
 fun get(uri:String):JSONObject { val u=URL(uri); require(u.protocol=="https") { "HTTPS required" }; val c=u.openConnection() as HttpsURLConnection; c.connectTimeout=8000; c.readTimeout=8000; c.instanceFollowRedirects=false; try { require(c.responseCode==200); val out=java.io.ByteArrayOutputStream(); c.inputStream.use { input -> val b=ByteArray(8192); while(true){ val n=input.read(b); if(n<0)break; require(out.size()+n<=4_000_000); out.write(b,0,n) } }; return JSONObject(out.toString("UTF-8")) } finally { c.disconnect() } }
 fun enc(s:String)=URLEncoder.encode(s,"UTF-8").replace("+","%20")
}
data class Catalog(val base:String,val type:String,val id:String,val name:String,val search:Boolean)
data class Item(val id:String,val type:String,val name:String,val poster:String,val description:String,val background:String="",val origin:String="")
class Addons(c:Context) {
 private val prefs=c.getSharedPreferences("addons",0)
 fun urls()=prefs.getStringSet("urls",emptySet())!!.toList()
 fun add(url:String):JSONObject { require(url.endsWith("/manifest.json")); val m=Net.get(url); require(m.has("id")); prefs.edit().putStringSet("urls",(urls()+url).toSet()).apply(); return m }
 fun remove(url:String){prefs.edit().putStringSet("urls",(urls()-url).toSet()).apply()}
 fun catalogs():List<Catalog> = urls().flatMap { url -> runCatching { val a=Net.get(url).optJSONArray("catalogs")?:JSONArray(); (0 until a.length()).map { i -> val o=a.getJSONObject(i); val extras=o.optJSONArray("extra")?:JSONArray(); Catalog(url.removeSuffix("/manifest.json"),o.getString("type"),o.getString("id"),o.optString("name",o.getString("id")),(0 until extras.length()).any { extras.optJSONObject(it)?.optString("name")=="search" }) } }.getOrDefault(emptyList()) }
 fun items(c:Catalog,q:String=""):List<Item> { val suffix=if(q.isNotBlank()&&c.search) "/search=${Net.enc(q)}" else ""; val a=Net.get("${c.base}/catalog/${Net.enc(c.type)}/${Net.enc(c.id)}$suffix.json").optJSONArray("metas")?:JSONArray(); return (0 until a.length()).map { val o=a.getJSONObject(it); Item(o.getString("id"),o.optString("type",c.type),o.optString("name"),o.optString("poster"),o.optString("description"),o.optString("background"),c.base) }.filter { q.isBlank()||c.search||it.name.contains(q,true) } }
 fun episodes(i:Item):List<Item> {if(i.type!="series")return listOf(i); val bases=(listOf(i.origin)+urls().map{it.removeSuffix("/manifest.json")}).filter{it.isNotBlank()}.distinct(); for(base in bases){val videos=runCatching{Net.get("$base/meta/${Net.enc(i.type)}/${Net.enc(i.id)}.json").optJSONObject("meta")?.optJSONArray("videos")}.getOrNull()?:continue; val items=(0 until videos.length()).mapNotNull{n->val v=videos.optJSONObject(n)?:return@mapNotNull null; val id=v.optString("id");if(id.isBlank())null else i.copy(id=id,name="S${v.optInt("season")} · E${v.optInt("episode")}  ${v.optString("title",v.optString("name"))}")};if(items.isNotEmpty())return items};return emptyList()}
 fun streams(i:Item):List<JSONObject> = urls().flatMap { url -> runCatching { val a=Net.get("${url.removeSuffix("/manifest.json")}/stream/${Net.enc(i.type)}/${Net.enc(i.id)}.json").optJSONArray("streams")?:JSONArray(); (0 until a.length()).map { a.getJSONObject(it) }.filter { it.optString("url").startsWith("https://") } }.getOrDefault(emptyList()) }
 fun favorites():List<Item>{val a=runCatching{JSONArray(prefs.getString("favorites","[]"))}.getOrDefault(JSONArray());return (0 until a.length()).map{val o=a.getJSONObject(it);Item(o.getString("id"),o.getString("type"),o.getString("name"),o.optString("poster"),o.optString("description"),o.optString("background"),o.optString("origin"))}}
 fun favorite(i:Item){val old=favorites();val next=if(old.any{it.id==i.id&&it.type==i.type})old.filterNot{it.id==i.id&&it.type==i.type}else (listOf(i)+old).take(200);val a=JSONArray();next.forEach{a.put(JSONObject().put("id",it.id).put("type",it.type).put("name",it.name).put("poster",it.poster).put("description",it.description).put("background",it.background).put("origin",it.origin))};prefs.edit().putString("favorites",a.toString()).apply()}
 fun pins()=prefs.getStringSet("pins",emptySet())!!.toSet()
 fun pin(c:Catalog){ val k=c.base+"|"+c.id; val p=pins(); prefs.edit().putStringSet("pins",if(k in p)p-k else p+k).apply() }
}
