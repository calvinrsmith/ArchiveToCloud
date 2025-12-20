#!/bin/bash

# $1 first file from split minus the 00000
# $2 the split.md5 file
# $3 start range
# $4 end range
# $5 dest directory

set -e

PREFIX=$1

for i in $(seq $3 $4);
do
  file="$PREFIX`printf %5d $i | sed 's/ /0/g'`"
    destfile=`echo $file | awk -F/ '{print $NF}'`
    echo $destfile
    atc_decrypt.sh $file $2 <$file >"$5/$destfile"
done
