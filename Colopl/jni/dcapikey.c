#include <string.h>
#include <jni.h>

#define KEY1 "colopl-cOlopg001"
#define KEY2 "yc5d5yyh"

jstring Java_jp_colopl_api_docomo_DoCoMoAPI_getApiKey1 (JNIEnv* env, jclass class) {
  jstring key = (*env)->NewStringUTF(env, KEY1);
  return key;
}

jstring Java_jp_colopl_api_docomo_DoCoMoAPI_getApiKey2 (JNIEnv* env, jclass class) {
  jstring key = (*env)->NewStringUTF(env, KEY2);
  return key;
}
