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

jstring Java_jp_colopl_MainActivity_getLocations (JNIEnv* env, jobject thiz) {
  jclass mainActivity = (*env)->GetObjectClass(env, thiz);
  jfieldID locationsField = (*env)->GetFieldID(env, mainActivity, "locations", "Ljava/util/List;");
  jobject locations = (*env)->GetObjectField(env, thiz, locationsField);

  jclass arrayList = (*env)->FindClass(env, "java/util/ArrayList");
  jmethodID arraySize = (*env)->GetMethodID(env, arrayList, "size", "()I");
  jmethodID arrayGet = (*env)->GetMethodID(env, arrayList, "get", "(I)Ljava/lang/Object;");
  int size = (*env)->CallIntMethod(env, locations, arraySize);
  if (size == 0) return NULL;

  jclass string = (*env)->FindClass(env, "java/lang/String");
  jmethodID concat = (*env)->GetMethodID(env, string, "concat", "(Ljava/lang/String;)Ljava/lang/String;");
  jmethodID substring = (*env)->GetMethodID(env, string, "substring", "(II)Ljava/lang/String;");
  jmethodID length = (*env)->GetMethodID(env, string, "length", "()I");
  jmethodID floatToString = (*env)->GetStaticMethodID(env, string, "valueOf", "(F)Ljava/lang/String;");
  jmethodID doubleToString = (*env)->GetStaticMethodID(env, string, "valueOf", "(D)Ljava/lang/String;");
  jmethodID longToString = (*env)->GetStaticMethodID(env, string, "valueOf", "(J)Ljava/lang/String;");

  jclass location = (*env)->FindClass(env, "android/location/Location");
  jmethodID getAccuracy  = (*env)->GetMethodID(env, location, "getAccuracy",  "()F");
  jmethodID getAltitude  = (*env)->GetMethodID(env, location, "getAltitude",  "()D");
  jmethodID getBearing   = (*env)->GetMethodID(env, location, "getBearing",   "()F");
  jmethodID getLatitude  = (*env)->GetMethodID(env, location, "getLatitude",  "()D");
  jmethodID getLongitude = (*env)->GetMethodID(env, location, "getLongitude", "()D");
  jmethodID getSpeed     = (*env)->GetMethodID(env, location, "getSpeed",     "()F");
  jmethodID getTime      = (*env)->GetMethodID(env, location, "getTime",      "()J");

  jobject l;
  jstring json = (*env)->NewStringUTF(env, "[");
  int i;
  for (i=0; i<size; i++) {
    l = (*env)->CallObjectMethod(env, locations, arrayGet, i);
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->NewStringUTF(env, "{ \"coords\":{ \"accuracy\":"));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->CallStaticObjectMethod(env, string, floatToString, (*env)->CallFloatMethod(env, l, getAccuracy)));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->NewStringUTF(env, ", \"altitude\":"));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->CallStaticObjectMethod(env, string, doubleToString,  (*env)->CallDoubleMethod(env, l, getAltitude)));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->NewStringUTF(env, ", \"altitudeAccuracy\":null, \"heading\":"));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->CallStaticObjectMethod(env, string, floatToString, (*env)->CallFloatMethod(env, l, getBearing)));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->NewStringUTF(env, ", \"latitude\":"));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->CallStaticObjectMethod(env, string, doubleToString, (*env)->CallDoubleMethod(env, l, getLatitude)));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->NewStringUTF(env, ", \"longitude\":"));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->CallStaticObjectMethod(env, string, doubleToString, (*env)->CallDoubleMethod(env, l, getLongitude)));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->NewStringUTF(env, ", \"speed\":"));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->CallStaticObjectMethod(env, string, floatToString, (*env)->CallFloatMethod(env, l, getSpeed)));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->NewStringUTF(env, " }, \"timestamp\":"));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->CallStaticObjectMethod(env, string, longToString, (*env)->CallLongMethod(env, l, getTime)));
    json = (*env)->CallObjectMethod(env, json, concat, (*env)->NewStringUTF(env, "},"));
  }
  json = (*env)->CallObjectMethod(env, json, substring, 0, (*env)->CallIntMethod(env, json, length)-1);
  json = (*env)->CallObjectMethod(env, json, concat, (*env)->NewStringUTF(env, "]"));

  jclass crypto = (*env)->FindClass(env, "jp/colopl/Crypto");
  jmethodID encrypt = (*env)->GetStaticMethodID(env, crypto, "encrypt", "(Ljava/lang/String;)Ljava/lang/String;");
  return (*env)->CallStaticObjectMethod(env, crypto, encrypt, json);
}
