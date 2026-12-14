package com.lumora.mobile
import androidx.media3.common.MediaItem
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.datasource.DefaultHttpDataSource
import org.json.JSONObject
fun playMedia(player:ExoPlayer, data:JSONObject) {
 val url=data.getString("url"); require(url.startsWith("https://"))
 val b=MediaItem.Builder().setUri(url)
 val drm=data.optJSONObject("drm")
 if(drm!=null){val license=drm.getString("licenseUrl");require(license.startsWith("https://"));val headers=mutableMapOf<String,String>();val h=drm.optJSONObject("headers");h?.keys()?.forEach{headers[it]=h.getString(it)};val scheme=when(drm.optString("scheme","widevine").lowercase()){ "widevine"->C.WIDEVINE_UUID;"clearkey"->C.CLEARKEY_UUID;else->error("Unsupported DRM scheme") };b.setDrmConfiguration(MediaItem.DrmConfiguration.Builder(scheme).setLicenseUri(license).setLicenseRequestHeaders(headers).build())}
 val mime=data.optString("mimeType");if(mime.isNotBlank())b.setMimeType(mime)
 val headers=mutableMapOf<String,String>();val h=data.optJSONObject("headers")?:data.optJSONObject("behaviorHints")?.optJSONObject("proxyHeaders")?.optJSONObject("request");h?.keys()?.forEach{headers[it]=h.getString(it)}
 val http=DefaultHttpDataSource.Factory().setDefaultRequestProperties(headers).setConnectTimeoutMs(8000).setReadTimeoutMs(12000)
 player.setMediaSource(DefaultMediaSourceFactory(http).createMediaSource(b.build()));player.prepare();player.playWhenReady=true
}
