#include <string.h>
#include <jni.h>

jstring Java_jp_colopl_MainActivity_updateLocation 
(JNIEnv* env, jobject thiz, jstring provider, jlong minTime, jfloat minDistance) {
  jclass context = (*env)->FindClass(env, "android/content/Context");
  jfieldID locationServiceField = (*env)->GetStaticFieldID(env, context, "LOCATION_SERVICE", "Ljava/lang/String;");
  jstring locationService = (*env)->GetStaticObjectField(env, context, locationServiceField);

  jclass mainActivity = (*env)->GetObjectClass(env, thiz);
  jmethodID getSystemService = (*env)->GetMethodID(env, mainActivity, "getSystemService", "(Ljava/lang/String;)Ljava/lang/Object;");
  jobject locationManagerObj = (*env)->CallObjectMethod(env, thiz, getSystemService, locationService);
  jfieldID locationManagerField = (*env)->GetFieldID(env, mainActivity, "locationManager", "Landroid/location/LocationManager;");
  (*env)->SetObjectField(env, thiz, locationManagerField, locationManagerObj);

  jclass locationManager = (*env)->FindClass(env, "android/location/LocationManager");
  jmethodID isProviderEnabled = (*env)->GetMethodID(env, locationManager, "isProviderEnabled", "(Ljava/lang/String;)Z");

  jclass string = (*env)->FindClass(env, "java/lang/String");
  jmethodID equals = (*env)->GetMethodID(env, string, "equals", "(Ljava/lang/Object;)Z");
  jstring gps = (*env)->NewStringUTF(env, "gps");
  jstring network = (*env)->NewStringUTF(env, "network");

  if (provider == NULL) {
    if ((*env)->CallBooleanMethod(env, locationManagerObj, isProviderEnabled, gps)) {
      provider = gps;
    } else if ((*env)->CallBooleanMethod(env, locationManagerObj, isProviderEnabled, network)) {
      provider = network;
    } else {
      return NULL;
    }
  } else if (!(*env)->CallBooleanMethod(env, provider, equals, gps)
          && !(*env)->CallBooleanMethod(env, provider, equals, network)
  ) {
    return NULL;
  }

  jmethodID requestLocationUpdates =
    (*env)->GetMethodID(env, locationManager, "requestLocationUpdates",
      "(Ljava/lang/String;JFLandroid/location/LocationListener;)V");
  (*env)->CallVoidMethod(env, locationManagerObj, requestLocationUpdates, provider, minTime, minDistance, thiz);

  return provider;
}
