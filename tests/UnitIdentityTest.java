// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.common;

import io.reikop.revia.i18n.UiText;
import io.reikop.revia.common.UnitIdentity.Facts;
import io.reikop.revia.common.UnitIdentity.Maker;

public final class UnitIdentityTest {
    private static void catalogue(){
        for(int i=0;i<Models.ROWS.length;i++){
            String[] row=Models.ROWS[i];
            String model=row[2];
            Maker expected=model.contains(".S5AM")?Maker.MOBIS:Maker.LG;
            Facts f=new Facts();
            f.model=model.toLowerCase(java.util.Locale.US);
            UnitIdentity id=new UnitIdentity(f);
            assert id.maker==expected&&id.known()&&id.exactModel&&id.model().equals(model):model;
            f=new Facts();
            f.info1=model.substring(0,model.indexOf('.'));
            f.info2=model.substring(model.indexOf('.')+1);
            id=new UnitIdentity(f);
            assert id.exactModel&&id.model().equals(model)&&id.maker==expected:model;
            f.info2=f.info2.substring(0,4);
            id=new UnitIdentity(f);
            assert id.known()&&!id.exactModel&&id.maker==expected:model;
            for(String code:row[3].split(" / ")){
                f=new Facts();f.product=code.toLowerCase(java.util.Locale.US)+"_kr";
                id=new UnitIdentity(f);
                assert id.known()&&id.code.equals(code)&&id.maker==Maker.UNKNOWN:code;
                boolean found=false;
                for(int candidate:id.candidates)if(candidate==i)found=true;
                assert found:code;
            }
        }
    }
    public static void main(String[] args){
        UiText.configure("ko","ko");
        Facts f=new Facts();
        f.product="jsn_kr";f.device="daudioplus_jsn_kr";f.model="daudioplus";
        f.maker="mobis";f.brand="hyundai";f.info1="JSNAS";f.info2="S5AM";f.onebin=f.product2=f.product;
        UnitIdentity id=new UnitIdentity(f);
        assert id.vehicle().equals("현대 벨로스터 N")&&id.supplier().equals("모비스");
        assert id.code.equals("JSN")&&id.model().equals("JSNAS.S5AMC.KR")&&!id.exactModel;
        UiText.configure("en","en");
        assert id.summary().equals("Hyundai Veloster N (JSN)  ·  Mobis");
        f.info1="JSAS";
        id=new UnitIdentity(f);
        assert id.conflict&&!id.known()&&id.model().isEmpty()&&id.maker==Maker.MOBIS;
        f=new Facts();f.product="  pD_Kr  ";f.device="daudiopluslow_pd_kr";
        id=new UnitIdentity(f);
        assert id.vehicle().equals("Hyundai i30")&&id.maker==Maker.MOBIS;
        assert id.candidates.length==2&&id.model().isEmpty();
        f.info1="PDAS";f.info2="S5AMN";
        assert new UnitIdentity(f).model().equals("PDAS.S5AMN.KR");
        f=new Facts();f.device="koecn";f.product="koecn";f.model="TCC893X_EVM";
        id=new UnitIdentity(f);
        assert !id.known()&&id.maker==Maker.LG&&id.platformOnly;
        f.lgApp=true;
        id=new UnitIdentity(f);assert !id.known()&&!id.platformOnly&&id.maker==Maker.LG;
        f.product2="jf_pe_kr";
        id=new UnitIdentity(f);
        assert id.vehicle().equals("Kia K5")&&id.code.equals("JF_PE")&&id.maker==Maker.LG;
        f.product2="jf_kr";id=new UnitIdentity(f);
        assert id.known()&&id.model().isEmpty()&&id.code.isEmpty()&&id.candidates.length==2;
        f.product2="BD19MY";id=new UnitIdentity(f);
        assert id.vehicle().equals("Kia K3")&&id.code.equals("BD_19MY");
        f=new Facts();f.lgLibrary=true;
        assert new UnitIdentity(f).maker==Maker.LG&&!new UnitIdentity(f).known();
        f.maker="Mobis";assert new UnitIdentity(f).maker==Maker.CONFLICT;
        f=new Facts();f.maker="LGE";f.brand="LGE";f.device="phone";
        assert new UnitIdentity(f).maker==Maker.UNKNOWN;
        f=new Facts();f.model="TCC893X_EVM";f.product="aosp_arm64";f.brand="Kia";
        assert new UnitIdentity(f).maker==Maker.UNKNOWN&&!new UnitIdentity(f).known();
        f.maker="LGE";
        assert new UnitIdentity(f).maker==Maker.LG&&!new UnitIdentity(f).known();
        f=new Facts();f.device="daudioplus_hyundaiF_kr";f.product="hyundaiF_kr";
        assert !new UnitIdentity(f).known();
        f=new Facts();f.product="JSN_KR_suffix";f.info1="PDASX";f.info2="S5AMX";
        assert !new UnitIdentity(f).known()&&new UnitIdentity(f).maker==Maker.UNKNOWN;
        f=new Facts();f.info1="JFDS";f.info2="S5AM";
        id=new UnitIdentity(f);assert id.conflict&&id.candidates.length==0;
        f=new Facts();f.info1="TQAS";f.info2="S5AMN.D5KR";
        id=new UnitIdentity(f);assert id.known()&&id.exactModel&&id.code.isEmpty();
        catalogue();
        System.out.println("PASS: automatic vehicle and head-unit labels, all model codes, ambiguity and conflicts");
    }
}
