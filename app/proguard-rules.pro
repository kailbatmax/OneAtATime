# Keep Glance ActionCallback zero-argument constructors
-keepclassmembers class com.example.widget.** {
    public <init>();
}
-keep class com.example.notifications.** { *; }
