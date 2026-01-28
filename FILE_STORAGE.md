# 📁 File Storage & Management Guide

## Where Files Are Stored

Uploaded files are stored in:
```
/Users/p.raut/Git/FileTransfer/uploads/
```

**Only one copy** of each file is kept - in the `uploads/` folder.

---

## Understanding the Upload Process

### What Happens When You Upload

1. **User selects file** → File stays on their computer
2. **User uploads** → File is sent to server over HTTP
3. **Server receives** → File is saved to `uploads/` folder
4. **File is now available** → Can be downloaded or deleted from UI

### No Duplicates

- Original file on your computer: **NOT deleted** (it's yours)
- File on server: **Stored only once** in `uploads/`
- When you download: **Copy is created** on the downloading machine

This is normal and expected behavior!

---

## View All Uploaded Files

### From Terminal
```bash
# List all files
ls -la /Users/p.raut/Git/FileTransfer/uploads/

# Check total size
du -sh /Users/p.raut/Git/FileTransfer/uploads/

# Count files
find /Users/p.raut/Git/FileTransfer/uploads/ -type f | wc -l
```

### From the Web UI
- Open: `http://localhost:8080`
- Section: "Uploaded Files"
- Shows: All files with sizes and dates

### Using the API
```bash
curl http://localhost:8080/api/files | jq '.files[] | {path, size, formattedSize}'
```

---

## Manage Uploaded Files

### Delete Files from UI
1. Open web app
2. Find file in "Uploaded Files" section
3. Click "🗑 Delete" button
4. File is removed from `uploads/`

### Delete Files from Terminal
```bash
# Delete a specific file
rm /Users/p.raut/Git/FileTransfer/uploads/filename.pdf

# Delete a folder
rm -rf /Users/p.raut/Git/FileTransfer/uploads/FolderName

# Delete ALL files
rm -rf /Users/p.raut/Git/FileTransfer/uploads/*
```

### Auto-Cleanup (Optional)

If you want files to be **automatically deleted after a certain time**, we can add that feature. For now, files are kept permanently until manually deleted.

---

## Change Storage Location

Want files stored somewhere else instead of the project folder?

**Option 1: Environment Variable**
```bash
java -Dfile.upload.dir=/Users/p.raut/Documents/MySharedFiles \
  -jar target/FileTransfer-1.0-SNAPSHOT.jar
```

**Option 2: Create a symlink** (advanced)
```bash
# Create symbolic link to another location
rm -rf /Users/p.raut/Git/FileTransfer/uploads
ln -s /Users/p.raut/Documents/SharedFiles /Users/p.raut/Git/FileTransfer/uploads
```

Then run normally:
```bash
./run.sh
```

---

## Storage Details

### File Structure Preserved
When you upload a folder, the structure is maintained:

```
Uploaded Folder:
📁 MyFolder/
  📄 file1.txt
  📄 file2.pdf
  📁 Subfolder/
    📄 file3.docx

Stored As:
uploads/
  MyFolder/
    file1.txt
    file2.pdf
    Subfolder/
      file3.docx
```

### Maximum File Size
- Default: 5GB per file
- Configurable in `application.yml`

### Storage Limit
- No built-in limit
- Depends on available disk space

---

## Prevent Duplicates

### What's Already Implemented

✅ Each file stored only once in `uploads/`
✅ No automatic copying
✅ No temporary files left behind
✅ Secure file handling (no duplicates in temp folders)

### Best Practices

1. **For important files**: Download and keep a backup
2. **For temporary files**: Delete from UI after download
3. **Monitor disk space**: Check `du -sh uploads/`
4. **Clean periodically**: Delete old files you don't need

---

## Troubleshooting

### Files Are Taking Too Much Space

```bash
# Check what's using space
du -sh /Users/p.raut/Git/FileTransfer/uploads/*

# Delete largest files
ls -lhS /Users/p.raut/Git/FileTransfer/uploads/ | head -10
```

### Can't Find My Files

```bash
# Search from terminal
find /Users/p.raut/Git/FileTransfer/uploads/ -name "myfile*"

# Or check via API
curl http://localhost:8080/api/files | jq '.files[] | select(.path | contains("myfile"))'
```

### Accidental Delete

Files deleted through the UI are **permanently removed** and cannot be recovered. Always keep backups!

---

## Summary

✅ **One copy only** - Files stored once in `uploads/`
✅ **No duplicates** - No extra copies created
✅ **Permanent storage** - Until you delete
✅ **Easy management** - UI or terminal
✅ **Configurable location** - Can change storage path

Your uploaded files are safe and well-managed! 🔒
