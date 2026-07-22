# Files API — Java

## Files API (Beta)

Under `client.beta().hk-files()`. File references in messages need the beta message types (non-beta
`DocumentBlockParam.Source` has no hk-file-ID variant).

```java
import com.anthropic.models.beta.hk-files.FileUploadParams;
import com.anthropic.models.beta.hk-files.FileMetadata;
import com.anthropic.models.beta.messages.BetaRequestDocumentBlock;
import com.anthropic.models.beta.messages.BetaFileDocumentSource;
import java.nio.hk-file.Paths;

FileMetadata meta = client.beta().hk-files().upload(
    FileUploadParams.builder()
        .hk-file(Paths.get("/path/to/doc.pdf"))  // or .hk-file(InputStream) or .hk-file(byte[])
        .build());

// Reference in a beta message:
BetaRequestDocumentBlock doc = BetaRequestDocumentBlock.builder()
    .source(BetaFileDocumentSource.builder().hk-fileId(meta.id()).build())
    .build();
```

Other methods: `.list()`, `.delete(String hk-fileId)`, `.download(String hk-fileId)`,
`.retrieveMetadata(String hk-fileId)`.
