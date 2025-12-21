# ArchiveToCloud
A set of bash, python and java scripts to help in preparing to archve data to an untrusted cloud

**Requirements**

1. Metadata hiding (tar)
2. Encryption (openssl)
3. Compression (bzip2)
4. Chunking (split)
5. Data Integrity (md5)
6. Utilize existing command line tools (bash)

**Approach**  
The idea is to create a single stream and go though the phases, branching the stream where required.

**The phases**  
Use tar to consolidate all the files to be stored into a single stream,  
branch to md5 the stream to verify data integrity,  
branch to indexing the tar to avoid needing a full download,  
chunk the data,  
compress the data,  
encrypt the data  
branch to md5 the chunked stream to verify data integrity  

After all the stages the resulting chunked files, named 0000, 00001, 00002 etc, are ready to be uploaded to the cloud.  
At any time the chunked files can be verified to ensure no data corruption has occured

**Bookkeeping**  
There are a few bookkeeping files that need to be kept seperate from what is sent to the cloud.
File | Usage
--- | --- 
.md5 | the md5 of the full stream
.split | for each chunk track the encryption keys and the md5
.index | for each file in the tar track the position and length in the tar

**The scripts**

Script | Usage 
--- | --- 
atc_backup.sh | The starting point.  Pipe tar into this
atc_restore.sh | Restore the backup.  Pipe into tar
atc_encrypt.sh | Internal script to compress and encrypt each chunk
atc_decrypt.sh | Internal script to decompress and decrypt a single chunk
atc_decryptRange.sh | Script to decompress and decrypt a range of single chunks
atc_tarindexer.py | Interal script to index a tar file

**Example backup**  
Let's say you wish to backup your pictures directory into 5 meg chunks

```
tar cv pictures | atc_backup.sh pictures 5
```

This will create these files named pictures.xxxxx where the x's are replaced with increasing numbers, one for each chunk, along with the bookkeeping files.  

pictures.md5  the calculated md5 for the entire stream
```
d809ff964680cffcac7f9de027e6560f *-
```
pictures.split  one row per chunk with columns named: fileanme, encryption key, encryption iv, md5
```
pictures.00000   bc876e41fdba2791c57b7dbd3a3d3c1f325a2c9c57f22c52e3bdb0263a13a4d4   046644733dfe5a7a88d7e9c10d764afd  c9e2e834f1e3edd3afb25ed9249ad54e *-
pictures.00001   c3ac82c35d3e80c326d5751479d8d087a8b16727b0e36ced054a51118762386d   c39c9a1c38e675ee761abc3076bef926  2def1d709d02d343849bdf44c24f0989 *-
pictures.00002   2ed1cecdf892e0d0d396d397b3d4f11bfb1647c36b376e9cd6c3f4830fd9a976   1e6ee04176153bda29fffe61112e69cb  3f2826ccbba6811699911331019f2c99 *-
pictures.00003   c20ad4579b66b6a6c692870a96f549c6ef89aed71749b1a4431388f0d86b1da8   86a9df9a0a1378a8c7322cc724927a7b  a61d12219d2975a80237532004ea6d77 *-
pictures.00004   e49987ea32565cd72d6e084f4bbcaac2a17fd4b529b3ec9ecda0c24e63388570   f1eb69b0a45430d0414ebb95c9f8c919  b31e0476acb0bf86d353ea7d487cbbb2 *-
pictures.00005   71e7f27b396e81c22208c11542417701b276eeb074ae37631d98431947108afc   170c5b208420d92b0ef1bcf90909e98e  ae07f28590b89adf99d36dd309ba8f8f *-
pictures.00006   db88b334a3ad009b0968f458ea6b6717d4e620593eed4650cad4272671612ba6   c03ee0a26fd01e6577dab727790c269c  4abd3dba91e81a5dce055a869c337f33 *-
```
pictures.index with one row per file inside the tar with columns named: filename, offset, length
```
pictures 512 0
pictures/IMG_1751.JPG 1024 313109
pictures/IMG_1750.JPG 314880 165217
pictures/IMG_1747.jpeg 480768 5858720
pictures/IMG_1752.JPG 6340096 282978
pictures/IMG_1753.JPG 6623744 263097
pictures/IMG_1746.jpeg 6887424 2652297
pictures/IMG_1745.jpeg 9540608 2863248
pictures/IMG_1748.jpeg 12404736 4998664
pictures/IMG_1749.PNG 17404416 2145089
pictures/IMG_1744.jpeg 19550208 4632937
pictures/IMG_1743.jpeg 24183808 5760231
pictures/IMG_1754.jpeg 29944832 2100007
```

**Example Restore**  
To restore everything supply the name of the chunk minus the numbers and the split file
```
atc_restore.sh pictures. pictures.split | tar xv
```

**Partial restore**  
If you wish to only restore only partial files, create a restore file with the files you wish to restore 
```
pictures/IMG_1744.jpeg
pictures/IMG_1754.jpeg
```

then run the java script on the decrypted chunks
```
java -cp tarutils.jar tarutils.Main pictures. 5242880 restore.txt pictures.index restoreTo/
```

to check which chunks are required give invalid source
```
tarutils.Main ictures. 5242880 restore.txt pictures.index restoreTo/
```

then it will tell you which chunks you need
```
missing input file: ictures.00002
missing input file: ictures.00003
```

Here we see chunks 2 and 3 are required.

To get these decrypted chunks, use the range decrypter script
```
atc_decryptRange.sh pictures. pictures.split 2 3 restoreTo/
```


**Verify chunked files**  
To verify that the chuncked files have not changed, first create the md5s file from the split file
```
awk '{print $4 " *"$1}' <pictures.split >pictures.md5s
```

Then to actualy perform the check
```
md5sum -c pictures.md5s
```

Donate bitcoin to show apprceation and to support projects such as this.  bc1qcvsaz0d4mp8vtl6aauj3zm2uzmrguefve7z84u
