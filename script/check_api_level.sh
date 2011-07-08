#!/bin/sh

GREP=`which grep`
if [ $# -ne 2 ]; then
	echo '-1'
	exit
fi

TARGET="^target=$1"
PRJROOT=$2

RESULT=`${GREP} -c "${TARGET}" ${PRJROOT}/default.properties`

if [ $? -eq 0 ]; then
	echo ${RESULT}
else
	echo '-1'
fi
