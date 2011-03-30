#include <string.h>
#include <jni.h>

#define ALGORITHM "AES"
#define KEY "0lqGTyfyK9I2kv5.YWnSYvcywHLbZbzJ"

jobject Java_jp_colopl_util_Crypto_getKeySpec (JNIEnv* env, jobject thiz) {
  jstring algorithm = (*env)->NewStringUTF(env, ALGORITHM);
  jstring key = (*env)->NewStringUTF(env, KEY);
  jclass string = (*env)->FindClass(env, "java/lang/String");
  jmethodID getBytes = (*env)->GetMethodID(env, string, "getBytes", "()[B");
  jbyteArray keyBytes = (*env)->CallObjectMethod(env, key, getBytes);
  jclass secretKeySpec = (*env)->FindClass(env, "javax/crypto/spec/SecretKeySpec");
  jmethodID secretKeySpecInit = (*env)->GetMethodID(env, secretKeySpec, "<init>", "([BLjava/lang/String;)V");
  return (*env)->NewObject(env, secretKeySpec, secretKeySpecInit, keyBytes, algorithm);
}
