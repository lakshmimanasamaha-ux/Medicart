package com.medicart.util;
import java.io.*; import java.util.*;
public final class PropertyUtil {
 private PropertyUtil(){}
 public static String getPropertyString(){
  Properties p=new Properties();
  try(InputStream in=PropertyUtil.class.getClassLoader().getResourceAsStream("db.properties")){
   if(in==null)throw new IllegalStateException("db.properties not found in src/main/resources");
   p.load(in);
  }catch(IOException e){throw new IllegalStateException("Unable to read database settings",e);}
  String host=p.getProperty("db.host","localhost"),port=p.getProperty("db.port","3306"),name=p.getProperty("db.name","medicartdb");
  return "jdbc:mysql://"+host+":"+port+"/"+name+"?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
 }
 public static Properties getProperties(){
  Properties p=new Properties();try(InputStream in=PropertyUtil.class.getClassLoader().getResourceAsStream("db.properties")){if(in==null)throw new IllegalStateException("db.properties missing");p.load(in);return p;}catch(IOException e){throw new IllegalStateException(e);}
 }
}
