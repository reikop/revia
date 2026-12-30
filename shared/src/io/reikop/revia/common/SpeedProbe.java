// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.common;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Optional, single public getter. Candidate names need in-car confirmation on Korean LG units.
 * Do not guess the unit or send the result to Telemetry, a trip, a report or an alert. */
final class SpeedProbe {
    private SpeedProbe(){}
    static Double sample(Class<?> api,Class<?> contextType,Object context)throws Exception{
        Method getter=api.getMethod("getCarSpeed");
        Class<?> result=getter.getReturnType();
        if(!(result==Integer.TYPE||result==Float.TYPE||result==Double.TYPE||Number.class.isAssignableFrom(result)))return null;
        Object manager=null;
        if(!Modifier.isStatic(getter.getModifiers())){
            Method factory;
            try{factory=api.getMethod("getInstance",contextType);}
            catch(NoSuchMethodException absent){factory=api.getMethod("getInstance");}
            if(!Modifier.isStatic(factory.getModifiers())||!api.isAssignableFrom(factory.getReturnType()))return null;
            manager=factory.getParameterTypes().length==0?factory.invoke(null):factory.invoke(null,context);
            if(manager==null)return null;
        }
        Object raw=getter.invoke(manager);
        if(!(raw instanceof Number))return null;
        double value=((Number)raw).doubleValue();
        return value>=0&&value<511?Double.valueOf(value):null;
    }
    static Double read(Class<?> contextType,Object app){
        String[] names={"com.lge.ivi.carinfo.CarInfoManager","com.lge.ivi.CarInfoManager"};
        for(String name:names)try{
            return sample(Class.forName(name,false,SpeedProbe.class.getClassLoader()),contextType,app);
        }catch(ClassNotFoundException missing){/* optional library or other namespace */}
        catch(Exception invalid){return null;}
        catch(LinkageError unsupported){return null;}
        return null;
    }
}
