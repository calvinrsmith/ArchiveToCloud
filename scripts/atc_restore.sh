#!/bin/bash

# $1 first file from split minus the 00000
# $2 the split.md5 file

set -e

PREFIX=$1

i=0
while [ $i != "done" ]; do
  file="$PREFIX`printf %5d $i | sed 's/ /0/g'`"
  if [[ -f $file ]]; then
    atc_decrypt.sh $file $2 <$file
    let "i+=1"
  else
    i="done"
  fi
done
