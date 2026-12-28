package br.com.biblia365.agenda;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;
public class ApkProvider extends ContentProvider {
private File apk() { return new File(getContext().getApplicationInfo().sourceDir); }
private boolean valid(Uri uri) { return "/Biblia365.apk".equals(uri.getPath()); }
@Override public boolean onCreate() { return true; }
@Override public String getType(Uri uri) { return valid(uri)?"application/vnd.android.package-archive":null; }
@Override public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
if(!valid(uri)||!"r".equals(mode)) throw new FileNotFoundException();
return ParcelFileDescriptor.open(apk(),ParcelFileDescriptor.MODE_READ_ONLY); }
@Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort) {
if(!valid(uri)) return null;
String[] cols=projection!=null?projection:new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE};
MatrixCursor cur=new MatrixCursor(cols); Object[] row=new Object[cols.length];
for(int i=0;i<cols.length;i++) if(OpenableColumns.DISPLAY_NAME.equals(cols[i])) row[i]="Biblia365.apk"; else if(OpenableColumns.SIZE.equals(cols[i])) row[i]=apk().length();
cur.addRow(row); return cur; }
@Override public Uri insert(Uri u,ContentValues v) { throw new UnsupportedOperationException(); }
@Override public int delete(Uri u,String s,String[] a) { throw new UnsupportedOperationException(); }
@Override public int update(Uri u,ContentValues v,String s,String[] a) { throw new UnsupportedOperationException(); }
}