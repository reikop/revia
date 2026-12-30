// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.common;

import io.reikop.revia.i18n.UiText;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Host entry point for identify_vehicle.py. Print only recognized catalogue values. */
public final class IdentifyVehicle {
    public static void main(String[] args)throws Exception{
        boolean en=args.length==1&&"en".equals(args[0]);
        UiText.configure(en?"en":"ko","");
        Properties p=new Properties();
        p.load(new InputStreamReader(System.in,StandardCharsets.UTF_8));
        UnitIdentity.Facts f=new UnitIdentity.Facts();
        f.product=p.getProperty("ro.product.name");
        f.device=p.getProperty("ro.product.device");
        f.model=p.getProperty("ro.product.model");
        f.brand=p.getProperty("ro.product.brand");
        f.maker=p.getProperty("ro.product.manufacturer");
        f.product2=p.getProperty("ro.product.name2");
        f.onebin=p.getProperty("ro.mobis.onebindir");
        f.info1=p.getProperty("ro.product.vehicleinfo1");
        f.info2=p.getProperty("ro.product.vehicleinfo2");
        f.lgCarType=p.getProperty("misc.configuration.carType");
        f.lgLibrary="yes".equals(p.getProperty("lgLibrary"));
        f.lgApp="yes".equals(p.getProperty("lgApp"));
        UnitIdentity id=new UnitIdentity(f);
        System.out.println(id.summary());
        if(id.candidates.length>0)System.out.println(id.modelHint());
        if(id.candidates.length>1)for(int i:id.candidates)System.out.println("  "+Models.ROWS[i][2]);
        System.out.println(en?"Identification only. Installation and signals are unverified.":
            "표시용 판별 결과입니다. 설치와 차량 신호는 별도 확인이 필요합니다.");
    }
}
