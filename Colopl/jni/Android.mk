LOCAL_PATH := $(call my-dir)

include $(CLEAR_VARS)

LOCAL_MODULE    := cryptograph
LOCAL_SRC_FILES := cryptograph.c

include $(BUILD_SHARED_LIBRARY)

#include $(CLEAR_VARS)
#
#LOCAL_MODULE    := location
#LOCAL_SRC_FILES := location.c
#
#include $(BUILD_SHARED_LIBRARY)
