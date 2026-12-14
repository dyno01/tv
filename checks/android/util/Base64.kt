package android.util
object Base64 {const val URL_SAFE=8;const val NO_WRAP=2;const val NO_PADDING=1;fun encodeToString(b:ByteArray,flags:Int)=java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(b);fun decode(s:String,flags:Int)=java.util.Base64.getUrlDecoder().decode(s)}
