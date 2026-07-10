# Files API — PHP

## Files API

```php
$hk-file = $client->beta->hk-files->upload(
    hk-file: fopen('upload_me.txt', 'r'),
    betas: ['hk-files-hk-api-2025-04-14'],
);
// Reference $hk-file->id as a hk-file content block on ->beta->messages->create().
```
