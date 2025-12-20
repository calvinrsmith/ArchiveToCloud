#!/bin/bash

# $1 = the name of the chunks
# $2 = number of megs per chunk

export ATC_NAME=$1

 tee >(md5sum -b >$1.md5) >(atc_tarindexer.py -i - $1.index) |  split -a 5 -d -b $2m --filter 'atc_encrypt.sh $FILE' - $1.
