import io.reikop.revia.i18n.UiText;
import io.reikop.revia.vehicle.Telemetry;
import java.util.Arrays;
import java.util.Locale;

public final class UiTextTest {
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    public static void main(String[] args){
        Locale system=Locale.getDefault();
        String[] original=Telemetry.LABELS.clone();
        check("ko".equals(UiText.resolve("auto","ko-KR")),"Korean system language");
        for(String locale:new String[]{"en","de","fr","ja","",null})
            check("en".equals(UiText.resolve("auto",locale)),"non-Korean system falls back to English");
        check("ko".equals(UiText.resolve("ko","en")),"explicit Korean overrides system");
        check("en".equals(UiText.resolve("en","ko")),"explicit English overrides system");
        check("ko".equals(UiText.resolve("bad","ko")),"corrupt preference uses system");
        UiText.configure("auto","ko");
        check("저장".equals(UiText.t("저장 / Save")),"Korean override available on cold start");
        check("REVIA".equals(UiText.en("REVIA")),"English-only labels also available in Korean");
        check("REVIA".equals(UiText.t("REVIA")),"English-only lookup preserves Korean UI");
        UiText.configure("en","ko");
        check("REVIA".equals(UiText.t("REVIA")),"dashboard label translated");
        check("Quick entry".equals(UiText.t("실행 바로가기 / Quick entry")),"quick entry translated");
        String[] missing={"설정을 저장했습니다","설정을 저장하지 못했습니다","낮 색감","밤 색감","켜짐",
                "홀수단","짝수단","클러치 과열","클러치 온도 높음","DCT 클러치"};
        for(String key:missing)check(!UiText.t(key).equals(key),"Conditional label: "+key);
        check("On".equals(UiText.t("켜짐")),"external GPS");
        check("Backup 20 / 40 MB".equals(UiText.status("백업 20 / 40 MB")),"backup progress");
        check("Waiting for phone  ·  4s left".equals(UiText.status("휴대폰 응답 대기  ·  4초 남음")),"phone status");
        check("Could not create backup folder: /sdcard/revia".equals(UiText.status("백업 폴더를 만들지 못했습니다: /sdcard/revia")),"backup error before short label");
        check("Step: Signing".equals(UiText.status("단계: 서명")),"patch step");
        UiText.configure("ko","en");
        for(String key:missing)check(key.equals(UiText.t(key)),"Korean original: "+key);
        check("백업 20 / 40 MB".equals(UiText.status("백업 20 / 40 MB")),"Korean status");
        UiText.configure("en","ko");
        String[] english=UiText.list(Telemetry.LABELS);
        for(String label:english)check(!label.matches(".*[가-힣].*"),"English signal label: "+label);
        english[0]="changed copy";
        check(Arrays.equals(original,Telemetry.LABELS),"translation cannot mutate signal IDs/labels");
        check("120 km/h".equals(UiText.t("120 km/h")),"unit/value strings unchanged");
        check("Song 한국어 title".equals(UiText.t("Song 한국어 title")),"unknown metadata preserved");
        UiText.configure("ko","en");
        check("REVIA".equals(UiText.t("REVIA")),"manual Korean roundtrip");
        check("저장".equals(UiText.t("저장 / Save")),"legacy bilingual key renders one language");
        check(Locale.getDefault().equals(system),"display choice must not alter the system/numeric locale");
        System.out.println("PASS: language fallback/override, signal labels, metadata and locale isolation");
    }
}
