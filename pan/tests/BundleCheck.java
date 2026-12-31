package io.reikop.revia.dashboard;

import io.reikop.revia.carplayhub.usb.UsbBundle;
import java.io.File;
import java.io.RandomAccessFile;
import java.security.MessageDigest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Exercise the real updater's signed prefix and byte offsets against the publishable ZIP. */
public final class BundleCheck {
    public static void main(String[] args)throws Exception{
        try(RandomAccessFile file=new RandomAccessFile(args[0],"r");ZipFile zip=new ZipFile(args[0])){
            byte[] prefix=new byte[ReleaseFile.PREFIX];
            file.readFully(prefix);
            ReleaseFile release=ReleaseFile.parse(prefix);
            ReleaseFile.need(release.bundle.release.equals(args[1]),"VERSION");
            byte[] buffer=new byte[65536];
            int source=2;
            for(UsbBundle.App app:release.bundle.apps){
                ZipEntry entry=zip.getEntry(UsbBundle.FOLDER+"/"+app.file);
                ReleaseFile.need(entry!=null&&entry.getMethod()==ZipEntry.STORED&&entry.getSize()==app.bytes,"ZIP");
                ReleaseFile.need(app.sha256.equals(UsbBundle.sha256(new File(args[source++]))),"APK");
                file.seek(release.offset(app));
                MessageDigest hash=MessageDigest.getInstance("SHA-256");
                for(int left=app.bytes;left>0;){
                    int n=Math.min(left,buffer.length);
                    file.readFully(buffer,0,n);hash.update(buffer,0,n);left-=n;
                }
                ReleaseFile.need(app.sha256.equals(UsbBundle.hex(hash.digest())),"RANGE");
            }
            ReleaseFile.Stop running=()->false;
            release.authorize(null,running,"jsn_kr",17); // no extra fetch for original head units
            ReleaseFile.Source ranges=(tag,start,length,out,stop)->{
                ReleaseFile.need(release.bundle.release.equals(tag)&&length==512,"RANGE");
                file.seek(start);
                byte[] bytes=new byte[length];
                file.readFully(bytes);
                out.write(bytes);
            };
            for(String product:new String[]{"pd_kr","js_kr","adpe_kr","tlfl_kr","qx_kr"}){
                release.authorize(ranges,running,product,17);
            }
            for(String product:new String[]{"extra_kr","unlisted-us"}){
                boolean compatible=UsbBundle.compatible(product,17,"daudioplus","",new String[]{"automotive"});
                release.authorize(ranges,running,product,17,compatible);
            }
            boolean lg=UsbBundle.compatible("koecn",17,"TCC893X_EVM","koecn",new String[]{"com.lge.ivi"});
            release.authorize(ranges,running,"koecn",17,lg);
            try{
                release.authorize(ranges,running,"koecn",17,false);
                throw new AssertionError("LG without required library accepted");
            }catch(ReleaseFile.Failure expected){ReleaseFile.need("DEVICE".equals(expected.code),"DEVICE");}
            try{
                release.authorize(ranges,running,"pd_kr2",17);
                throw new AssertionError("wrong product accepted");
            }catch(ReleaseFile.Failure expected){ReleaseFile.need("DEVICE".equals(expected.code),"DEVICE");}
            System.out.println("Verified signed USB/OTA release "+args[1]+", six legacy products, D-Audio Plus, LG and both APK ranges");
            if(args.length>4){
                // the notes asset: the update key, this release, and the same text the new dashboard APK carries
                String text=ReleaseNotes.verify(args[1],java.nio.file.Files.readAllBytes(new File(args[4]).toPath()));
                ReleaseFile.need(text.equals(ReleaseNotes.fromApk(new File(args[2]))),"NOTES");
                System.out.println("Verified signed release notes "+args[1]);
            }
        }
    }
}
