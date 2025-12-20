#/bin/bash

# $1 = the file name for current chunk

KEY=`dd if=/dev/urandom bs=1 count=32 2>/dev/null | od -An -vtx1 | tr -d '\n' | tr -d ' '`
IV=`dd if=/dev/urandom bs=1 count=16 2>/dev/null | od -An -vtx1 | tr -d '\n' | tr -d ' '`

echo -n $1 ' ' $KEY ' ' $IV ' ' >>$ATC_NAME.split

FN=$1

bzip2 -z | openssl enc -e -aes-256-cbc -K $KEY -iv $IV | tee >(md5sum -b >>$ATC_NAME.split)  >$FN

