# ✅ File Reference System - No Duplicate Copies!

## What Changed

Previously, files were **copied** to the `uploads/` folder, creating duplicates.

Now, files are **NOT copied**. Instead:
1. Original file stays in its original location
2. Only a **reference** (metadata) is stored
3. Download reads from the original location
4. **Zero disk space wasted on duplicates!**

---

## How It Works

### Upload Process (New)

```
Step 1: User selects file from their computer
        /Users/p.raut/Documents/MyFile.pdf (stays here)
        
Step 2: User uploads
        → Server receives file info
        
Step 3: Server stores REFERENCE only
        uploads/.metadata/MyFile.ref (contains: /Users/p.raut/Documents/MyFile.pdf)
        
Step 4: Original file untouched
        /Users/p.raut/Documents/MyFile.pdf (still here, not copied)
        
Result: NO COPY CREATED ✅
```

### Download Process (New)

```
User clicks Download MyFile.pdf
        ↓
Server reads reference: /Users/p.raut/Documents/MyFile.pdf
        ↓
Reads file from ORIGINAL LOCATION
        ↓
Sends to user's browser
        ↓
User gets file from original location ✅
```

---

## Benefits

✅ **No disk space wasted** - Files not copied
✅ **Faster uploads** - Just stores reference, no copy operation
✅ **Real-time sync** - Changes to original file are immediately reflected
✅ **Better management** - Files stay where they are
✅ **Lower storage cost** - No duplicates

---

## Practical Example

### Scenario

You have:
- `Documents/Project/report.pdf` (100 MB)
- You upload it via the web app

### Before (Old Way)
```
Documents/Project/report.pdf        (100 MB) - Original
uploads/report.pdf                  (100 MB) - Copy
Total disk used: 200 MB ❌
```

### After (New Way)
```
Documents/Project/report.pdf        (100 MB) - Original
uploads/.metadata/report.ref        (150 bytes) - Reference only
Total disk used: 100 MB ✅
```

**Saves 100 MB per file!**

---

## Using the Feature

### Upload Files (Same As Before)

Web UI or API - just upload as normal:
```bash
# Via Web UI
1. Open http://localhost:8080
2. Drag & drop or select files
3. Click upload

# Via cURL
curl -X POST http://localhost:8080/api/upload \
  -F "files=@/Users/p.raut/Documents/report.pdf"
```

### Download Files (Same As Before)

```bash
# Via Web UI
1. Click Download button next to file

# Via cURL
curl -O http://localhost:8080/api/download?path=report.pdf
```

### View Uploaded Files

```bash
# List files (shows what's registered)
curl http://localhost:8080/api/files | jq '.files'

# Check metadata
ls -la /Users/p.raut/Git/FileTransfer/uploads/.metadata/
```

---

## What Gets Stored

### In uploads/.metadata/ folder

Each uploaded file gets a `.ref` file:

```
uploads/
└── .metadata/
    ├── report.ref          (contains: /Users/p.raut/Documents/report.pdf)
    ├── photo.ref          (contains: /Users/p.raut/Pictures/photo.jpg)
    └── archive.ref        (contains: /backup/old/archive.zip)
```

These `.ref` files are tiny (~100-200 bytes) and contain the original file path.

---

## Important Notes

### Original Files Must Stay

The original files **MUST remain** in their original locations for downloads to work:

```
✅ Works:
- Upload: /Users/p.raut/Documents/file.pdf
- Original file stays at: /Users/p.raut/Documents/file.pdf
- Download: Works! Reads from original location

❌ Doesn't work:
- Upload: /Users/p.raut/Documents/file.pdf
- Then delete or move the original file
- Download: Fails! File not found
```

### Best Practices

1. **Keep original files where they are**
   - Don't delete or move them after uploading
   - Server reads from this location for downloads

2. **Organize your files properly**
   - Use folders that won't be deleted
   - Consider using a shared folder for easier access

3. **Delete from UI when done**
   - Delete from web UI removes the `.ref` file only
   - Original file stays untouched

---

## Managing References

### View All Registered Files

```bash
# Via API
curl http://localhost:8080/api/files | jq '.files[] | {path, formattedSize}'

# Via Terminal
ls -la /Users/p.raut/Git/FileTransfer/uploads/.metadata/
```

### Delete a Reference

```bash
# Via Web UI
1. Find file in "Uploaded Files"
2. Click "🗑 Delete"
3. Removes the .ref file only
4. Original file remains untouched

# Via API
curl -X DELETE http://localhost:8080/api/delete?path=filename.pdf

# Via Terminal
rm /Users/p.raut/Git/FileTransfer/uploads/.metadata/filename.ref
```

### Delete All References

```bash
# Via Terminal
rm -rf /Users/p.raut/Git/FileTransfer/uploads/.metadata/*

# Note: Original files are NOT affected
```

---

## Troubleshooting

### Download Says "File Not Found"

**Reason**: Original file was moved or deleted

**Solution**:
```bash
# Find where the file is now
find ~ -name "filename.pdf" 2>/dev/null

# Update the reference manually (if needed)
echo "/new/path/to/filename.pdf" > /Users/p.raut/Git/FileTransfer/uploads/.metadata/filename.ref
```

### File Appears Twice in List

**Reason**: Shouldn't happen, but if it does:

```bash
# Check for duplicate references
ls -la /Users/p.raut/Git/FileTransfer/uploads/.metadata/ | grep filename

# Remove duplicates
rm /Users/p.raut/Git/FileTransfer/uploads/.metadata/filename_*.ref
```

### Original File Location Changed

If you move the original file:

```bash
# Option 1: Re-upload from new location
# Delete old reference, upload again

# Option 2: Update reference manually
echo "/new/location/filename.pdf" > /Users/p.raut/Git/FileTransfer/uploads/.metadata/filename.ref
```

---

## File Organization Recommendations

### Good Setup
```
~/Shared/
├── Documents/
│   ├── report.pdf
│   └── spreadsheet.xlsx
├── Photos/
│   ├── vacation/
│   │   ├── photo1.jpg
│   │   └── photo2.jpg
│   └── family.jpg
└── Videos/
    └── recording.mp4

# All files stay here and are registered via web app
```

### Bad Setup
```
~/Downloads/  ← Files get deleted frequently
    └── temp-file.pdf

❌ Don't upload from Downloads
❌ File will be deleted, download will fail
```

---

## Summary

✅ **New System**: Files stored as references, not copies
✅ **Zero Duplicates**: Original file + tiny .ref file only
✅ **Efficient**: No wasted disk space
✅ **Fast**: Upload just registers reference
✅ **Real-time**: Changes reflected immediately
✅ **Safe**: Original files untouched

---

## Run the Updated App

```bash
cd /Users/p.raut/Git/FileTransfer
./run.sh
```

Then use as normal - but now **without duplicates!** 🎉
