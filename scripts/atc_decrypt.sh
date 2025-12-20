#!/bin/bash

# $1 = file to decrypt
# $2 = split.md5 file

KEY=`grep $1 $2 | awk '{print $2}'`
IV=`grep $1 $2 | awk '{print $3}'`
openssl enc -d -aes-256-cbc -K $KEY -iv $IV | bzip2 -d 
