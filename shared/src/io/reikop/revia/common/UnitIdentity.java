// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.common;

import io.reikop.revia.i18n.UiText;
import java.util.Locale;

/** Read-only identity for display. Model labels, car variants and head unit makers are distinct facts. */
public final class UnitIdentity {
    enum Maker { UNKNOWN, MOBIS, LG, CONFLICT }
    static final class Facts {
        String maker,brand,device,product,model,product2,onebin,info1,info2,lgCarType;
        boolean lgLibrary,lgApp;
    }
    final Maker maker;
    final boolean conflict,exactModel,platformOnly;
    private final int family;
    final int[] candidates;
    final String code;

    private static String key(String s){return s==null?"":s.trim().toUpperCase(Locale.US);}
    private static String compact(String s){return s.replace("_","");}
    private static boolean daudio(String s){
        return s.equals("DAUDIOPLUS")||s.startsWith("DAUDIOPLUS_")||
               s.equals("DAUDIOPLUSLOW")||s.startsWith("DAUDIOPLUSLOW_");
    }
    private static boolean lg(String s){
        return s.equals("LGE")||s.equals("LG")||s.equals("LG ELECTRONICS")||s.equals("LGELECTRONICS");
    }
    private static boolean mobis(String s){
        return s.equals("MOBIS")||s.equals("HYUNDAI MOBIS")||s.equals("HYUNDAIMOBIS");
    }
    private static String series(String model){return model.substring(model.indexOf('.')+1,model.lastIndexOf('.'));}
    private static boolean seriesIs(String part,String prefix){
        return part.equals(prefix)||part.equals(prefix+"C")||part.equals(prefix+"N");
    }
    private static String regionCode(String raw,boolean headUnit){
        if(daudio(raw)&&raw.contains("_"))raw=raw.substring(raw.indexOf('_')+1);
        if(raw.endsWith("_KR"))return raw.substring(0,raw.length()-3);
        return headUnit?raw:"";
    }

    // Intersect matches across all recognized sources. Missing or generic values contribute nothing.
    private static final class Match {
        final boolean[] possible=new boolean[Models.ROWS.length];
        boolean found,exact;
        String code="";
        Match(){java.util.Arrays.fill(possible,true);}
        void intersect(boolean[] matches){
            found=true;
            for(int i=0;i<possible.length;i++)possible[i]&=matches[i];
        }
        boolean model(String value){
            if(value.isEmpty())return false;
            int index=Models.find(value);
            if(index<0)return false;
            boolean[] matches=new boolean[possible.length];
            matches[index]=true;intersect(matches);exact=true;
            return true;
        }
        boolean prefix(String value){
            if(value.isEmpty())return false;
            boolean[] matches=new boolean[possible.length];
            boolean any=false;
            for(int i=0;i<possible.length;i++){
                String m=Models.ROWS[i][2];
                if(m.startsWith(value+".")){matches[i]=true;any=true;}
            }
            if(any)intersect(matches);
            return any;
        }
        void variant(String value){variant(value,false);}
        void variant(String value,boolean lgOnly){
            if(value.isEmpty()||!value.matches("[A-Z0-9]+(_[A-Z0-9]+)*"))return;
            boolean[] matches=new boolean[possible.length];
            boolean any=false;
            String hint=compact(value);
            // JF and YG are both catalogue codes and prefixes of other equipment variants.
            for(int i=0;i<possible.length;i++){
                if(lgOnly&&!Models.ROWS[i][2].contains(".S5AL"))continue;
                for(String v:Models.ROWS[i][3].split(" / ")){
                    for(int end=v.length();end>0;end=v.lastIndexOf('_',end-1)){
                        if(compact(v.substring(0,end)).equals(hint)){
                            matches[i]=true;any=true;break;
                        }
                    }
                }
            }
            if(any){intersect(matches);code=hint;}
        }
        String commonCode(int[] candidates){
            String result="";
            for(int index:candidates){
                String[] codes=Models.ROWS[index][3].split(" / ");
                String selected=codes.length==1?codes[0]:"";
                for(String v:codes)if(compact(v).equals(code))selected=v;
                if(selected.isEmpty()||(!result.isEmpty()&&!result.equals(selected)))return "";
                result=selected;
            }
            return result;
        }
    }

    UnitIdentity(Facts f){
        String manufacturer=key(f.maker),brand=key(f.brand),product=key(f.product),device=key(f.device);
        String model=key(f.model),a=key(f.info1),b=key(f.info2);
        boolean board=product.equals("KOECN")||device.equals("KOECN");
        boolean da=daudio(model)||daudio(device)||daudio(product);
        boolean isMobis=mobis(manufacturer)||mobis(brand)||da;
        // LG also makes phones. A phone brand or a generic TCC board alone is insufficient.
        boolean lgMaker=lg(manufacturer)||lg(brand);
        boolean isLg=f.lgLibrary||f.lgApp||board||(lgMaker&&model.equals("TCC893X_EVM"));
        String platform=b.matches("(S5A[ML][CN][.](D[45]A?)?|P5BLC[.])KR")?b.substring(0,5):b;
        boolean m=seriesIs(platform,"S5AM"),l=seriesIs(platform,"S5AL");
        // P5 identifiers describe the Premium catalogue, without assuming an Android supplier.
        boolean premium=platform.equals("P5BL")||platform.equals("P5BLC");
        boolean headUnit=isMobis||isLg||m||l||premium;
        Match match=new Match();
        // LG uses one board name across many vehicles. The configured car type
        // is an optional variant hint, never proof of the full model.
        if(board)match.variant(key(f.lgCarType),true);
        for(String field:new String[]{product,device,model,key(f.product2),key(f.onebin)}){
            if(match.model(field)){
                isMobis|=field.contains(".S5AM");isLg|=field.contains(".S5AL");
            }else if(!match.prefix(field)){
                match.variant(regionCode(field,headUnit));
            }
        }
        if(match.model(a)){
            isMobis|=a.contains(".S5AM");isLg|=a.contains(".S5AL");
        }else if(!a.isEmpty()){
            if(!match.prefix(a))match.variant(regionCode(a,true));
            if(!b.isEmpty()&&!match.model(a+"."+b))match.model(a+"."+b+".KR");
        }
        if(lgMaker&&(match.found||da||m))isLg=true;
        isMobis|=m;
        isLg|=l;
        if(match.found&&(m||l||premium)){
            for(int i=0;i<match.possible.length;i++){
                if(!series(Models.ROWS[i][2]).startsWith(platform))match.possible[i]=false;
            }
        }else if(match.found&&!match.exact&&isMobis!=isLg){
            // AD, TQ and IONIQ HEV occur on both Mobis and LG units.
            boolean narrow=false;
            for(int i=0;i<match.possible.length;i++){
                if(match.possible[i]&&series(Models.ROWS[i][2]).startsWith(isMobis?"S5AM":"S5AL"))narrow=true;
            }
            if(narrow)for(int i=0;i<match.possible.length;i++){
                if(series(Models.ROWS[i][2]).startsWith(isMobis?"S5AL":"S5AM"))match.possible[i]=false;
            }
        }
        maker=isMobis&&isLg?Maker.CONFLICT:isMobis?Maker.MOBIS:isLg?Maker.LG:Maker.UNKNOWN;
        platformOnly=maker==Maker.LG&&board&&!f.lgLibrary&&!f.lgApp&&!lgMaker&&!l&&!match.exact;
        int size=0,first=-1;
        boolean different=false;
        if(match.found)for(int i=0;i<match.possible.length;i++)if(match.possible[i]){
            if(first<0)first=i;
            else if(!Models.ROWS[i][0].equals(Models.ROWS[first][0]))different=true;
            size++;
        }
        conflict=match.found&&(size==0||different);
        family=conflict?-1:first;
        candidates=new int[conflict?0:size];
        int j=0;
        if(family>=0)for(int i=0;i<match.possible.length;i++)if(match.possible[i])candidates[j++]=i;
        exactModel=match.exact&&candidates.length==1;
        code=match.commonCode(candidates);
    }
    private static String text(String ko,String en){return "ko".equals(UiText.language())?ko:en;}
    private static String powertrain(int index){
        String[] row=Models.ROWS[index];
        if(!row[2].contains(".S5AL"))return "";
        String code="_"+row[3]+"_";
        if(code.contains("_HEV_"))return text(" 하이브리드"," Hybrid");
        if(code.contains("_PHEV_"))return " PHEV";
        if(code.contains("_EV_"))return " EV";
        return "";
    }
    static String label(int index){
        String[] row=Models.ROWS[index];
        String name=text(row[0],row[1]);
        return name+("JSN".equals(row[3])?" N":powertrain(index));
    }
    public boolean known(){return family>=0;}
    public String vehicle(){
        if(conflict)return text("차종 정보 불일치","Vehicle info conflict");
        if(!known())return text("차종 미확인","Vehicle unknown");
        // Codes such as DE and YG can span different powertrains.
        String kind=powertrain(family);
        for(int i:candidates)if(!kind.equals(powertrain(i)))return text(Models.ROWS[family][0],Models.ROWS[family][1]);
        return label(family);
    }
    public String supplier(){
        switch(maker){
            case MOBIS:return text("모비스","Mobis");
            case LG:return platformOnly?text("LG 추정","Likely LG"):"LG";
            case CONFLICT:return text("내비 정보 불일치","Head unit conflict");
            default:return text("내비 미확인","Head unit unknown");
        }
    }
    String model(){
        if(candidates.length==1)return Models.ROWS[candidates[0]][2];
        return "";
    }
    String modelHint(){
        if(candidates.length==1)return model()+(exactModel?"":text(" 추정"," (likely)"));
        if(candidates.length>1)return text("모델 후보 "+candidates.length+"개",candidates.length+" possible units");
        return "";
    }
    public String summary(){
        return vehicle()+(code.isEmpty()?"":" ("+code+")")+"  ·  "+supplier();
    }
}
