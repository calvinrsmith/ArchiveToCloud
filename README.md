# ArchiveToCloud
A set of bash and python scripts to help archving to untrusted cloud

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

After all the stages the resulting files are ready to be uploaded to the cloud.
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
atc_decrypt.sh | Script to decompress and decrypt a single chunk
atc_decryptRange.sh | Script to decompress and decrypt a range of single chunks
atc_tarindexer.py | Interal script to index a tar file

**Example backup**
Let's say you wish to backup your pictures directory

```
tar cv pictures | atc_backup.sh 
```

**Example Restore**

