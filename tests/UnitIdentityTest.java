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
            Maker expected=model.contains(".S5AM")?Maker.MOBIS:model.contains(".S5AL")?Maker.LG:Maker.UNKNOWN;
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
                assert id.known()&&!id.exactModel&&id.maker==Maker.UNKNOWN:code;
                boolean found=false;
                for(int candidate:id.candidates)if(candidate==i)found=true;
                assert found:code;
                f.model=model;
                id=new UnitIdentity(f);
                assert id.exactModel&&id.code.equals(code)&&id.model().equals(model):model+" "+code;
                if(model.contains(".S5AL")){
                    f=new Facts();f.product="koecn";f.lgCarType=code;
                    id=new UnitIdentity(f);
                    assert id.known()&&!id.exactModel&&id.maker==Maker.LG:code;
                    found=false;
                    for(int candidate:id.candidates){
                        assert Models.ROWS[candidate][2].contains(".S5AL"):code;
                        if(candidate==i)found=true;
                    }
                    assert found:model+" "+code;
                }
            }
        }
    }
    private static void lgCarType(){
        Facts f=new Facts();f.lgCarType="CK_20MY";
        assert !new UnitIdentity(f).known();
        f.device="koecn";f.model="TCC893X_EVM";f.lgCarType=" ck_20my ";
        UnitIdentity id=new UnitIdentity(f);
        assert id.model().equals("CKCS.S5ALC.KR")&&!id.exactModel;
        f.lgCarType="JF";id=new UnitIdentity(f);
        assert id.candidates.length==7&&id.code.isEmpty()&&id.model().isEmpty();
        f.lgCarType="AD";id=new UnitIdentity(f);
        assert id.model().equals("ADAS.S5ALN.KR")&&!id.exactModel;
        f.lgCarType="UM_19MY";id=new UnitIdentity(f);
        assert id.candidates.length==2&&id.model().isEmpty();
        for(String value:new String[]{null,"","NONE","JSN","PD","FE","UNKNOWN","BD;other"}){
            f.lgCarType=value;
            assert !new UnitIdentity(f).known():value;
        }
        f.lgCarType="CK_20MY";f.info1="YDAS";
        assert new UnitIdentity(f).conflict;
    }
    private static void k7Hybrid(){
        Facts f=new Facts();f.device="koecn";f.lgCarType="YG";
        UnitIdentity id=new UnitIdentity(f);
        assert id.vehicle().equals("Kia K7")&&!id.exactModel;
        f.lgCarType="YG_HEV";id=new UnitIdentity(f);
        assert id.vehicle().equals("Kia K7 Hybrid")&&id.candidates.length==4&&id.model().isEmpty();
        f.lgCarType="YG_HEV_18MY";id=new UnitIdentity(f);
        assert id.vehicle().equals("Kia K7 Hybrid")&&id.candidates.length==2&&id.model().isEmpty();
        for(String model:new String[]{"YGAH.S5ALN.KR","YGAH.S5ALC.KR","YGBH.S5ALN.KR","YGBH.S5ALC.KR"}){
            f.lgCarType=null;f.model=model;id=new UnitIdentity(f);
            assert id.exactModel&&id.model().equals(model)&&id.vehicle().equals("Kia K7 Hybrid");
            UiText.configure("ko","");
            assert id.vehicle().equals("기아 K7 하이브리드");
            UiText.configure("en","");
        }
        f.model="YGDS.S5ALC.KR";
        assert new UnitIdentity(f).vehicle().equals("Kia K7");
        f.lgCarType="YG_HEV";
        assert new UnitIdentity(f).conflict;
    }
    private static void niroPowertrain(){
        Facts f=new Facts();f.device="koecn";f.lgCarType="DE";
        UnitIdentity id=new UnitIdentity(f);
        assert id.vehicle().equals("Kia Niro")&&!id.exactModel;
        f.lgCarType="DE_EV";id=new UnitIdentity(f);
        assert id.vehicle().equals("Kia Niro EV")&&id.candidates.length==2&&id.model().isEmpty();
        f.lgCarType="DE_HEV_19MY";id=new UnitIdentity(f);
        assert id.vehicle().equals("Kia Niro Hybrid")&&id.candidates.length==2&&id.model().isEmpty();
        f.lgCarType="DE_PHEV";id=new UnitIdentity(f);
        assert id.vehicle().equals("Kia Niro PHEV")&&id.model().equals("DEAP.S5ALC.KR")&&!id.exactModel;
        f.model="DEBE.S5ALC.KR";
        assert new UnitIdentity(f).conflict;
    }
    private static void sharedCodes(){
        Facts f=new Facts();f.product="ad_kr";
        UnitIdentity id=new UnitIdentity(f);
        assert id.known()&&id.candidates.length==3&&id.model().isEmpty()&&id.code.equals("AD");
        f.device="daudioplus_ad_kr";
        id=new UnitIdentity(f);
        assert id.candidates.length==2&&id.maker==Maker.MOBIS;
        for(int index:id.candidates)assert Models.ROWS[index][4].equals("standard");
        f.device="koecn";
        id=new UnitIdentity(f);
        assert id.model().equals("ADAS.S5ALN.KR")&&!id.exactModel&&id.maker==Maker.LG;
        f.product="ae_hev_kr";
        assert new UnitIdentity(f).code.equals("AE_HEV");
        f.device="daudioplus";
        assert new UnitIdentity(f).code.equals("AEHEV");
        f=new Facts();f.product="jfhev_kr";
        id=new UnitIdentity(f);
        assert id.candidates.length==3&&id.code.isEmpty()&&id.model().isEmpty();
        f.info1="JFCH";f.info2="S5ALC.KR";
        assert new UnitIdentity(f).code.equals("JF_HEV_PE");
        f=new Facts();f.product="yg_kr";f.info1="YGCS";f.info2="S5ALN";
        id=new UnitIdentity(f);
        assert id.exactModel&&id.model().equals("YGCS.S5ALN.KR")&&id.code.equals("YG_18MY");
        f=new Facts();f.product="rj_kr";
        id=new UnitIdentity(f);
        assert id.candidates.length==3&&id.code.equals("RJ")&&id.model().isEmpty();
        f.info1="RJBS";f.info2="P5BLC.KR";
        id=new UnitIdentity(f);
        assert id.vehicle().equals("Kia K9")&&id.exactModel&&id.maker==Maker.UNKNOWN;
        f.info2="S5ALN";
        assert new UnitIdentity(f).conflict;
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
        assert id.known()&&id.model().isEmpty()&&id.code.isEmpty()&&id.candidates.length==7;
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
        sharedCodes();
        lgCarType();
        k7Hybrid();
        niroPowertrain();
        System.out.println("PASS: automatic vehicle and head-unit labels, all model codes, ambiguity and conflicts");
    }
}
