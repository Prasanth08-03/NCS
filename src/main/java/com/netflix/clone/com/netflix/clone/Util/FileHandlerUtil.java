package com.netflix.clone.com.netflix.clone.Util;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileHandlerUtil {

    private FileHandlerUtil(){

    }

   public static String extractFileExtraction(String originalFileName){
        String FileExtension ="";
        if(originalFileName != null && originalFileName.contains(".")){
            FileExtension=originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        return FileExtension;
   }

   public static Path findFileByUuid(Path Directory,String Uuid) throws Exception{
        return Files.list(Directory)
                .filter(path -> path.getFileName().toString().startsWith(Uuid))
                .findFirst()
                .orElseThrow(()-> new RuntimeException("File is not found for Uuid:"+Uuid));


   }

   public static String detectVideoContentType(String FileName){
        if(FileName == null){
            return "video/mp4";

        }
        if(FileName.endsWith(".webm")) return "video/webm";
        if(FileName.endsWith(".ogg")) return "video/ogg";
        if (FileName.endsWith(".mkv")) return "video/x-matroska";
        if (FileName.endsWith(".avi")) return "video/x-msvideo";
        if(FileName.endsWith(".mov")) return "video/quicktime";
        if (FileName.endsWith(".flv")) return "video/x-flv";
        if (FileName.endsWith(".wmv")) return "video/x-ms-wmv";
        if (FileName.endsWith(".m4v")) return "video/x-m4v";
        if(FileName.endsWith(".3gp"))return"video/3gpp";
        if(FileName.endsWith(".mpg") || FileName.endsWith(".mpeg")) return "video/mpeg";

        return "video/mp4";
   }
   public  static String detectImageContentType(String FileName){

        if(FileName ==null) return "image/jpeg";

        if(FileName.endsWith(".png")) return "image/png";
       if(FileName.endsWith(".gif")) return "image/gif";
       if(FileName.endsWith(".webp")) return "image/webp";

       return "image/jpeg";
   }
   public static long[] parseRangeHeader(String rangeHeader,long fileLength){
        String [] ranges=rangeHeader.replace("bytes=","").split("-");
        long rangeStart =Long.parseLong(ranges[0]);
        long rangeEnd = ranges.length>1 && !ranges[0].isEmpty() ? Long.parseLong(ranges[1]) : fileLength-1;
        return new long[]{rangeStart,rangeEnd};
   }
   public static Resource createRangeResource(Path filePath, long rangeStart,long rangeLength) throws IOException {
     RandomAccessFile  fileReader =new RandomAccessFile(filePath.toFile(),"r");

     fileReader.seek(rangeStart);

       InputStream partialContentStream = new InputStream() {


           private long totalBytesRead =0;
           @Override
           public int read() throws IOException {
               if(totalBytesRead>=rangeLength){
                   fileReader.close();
                   return -1;
               }
               totalBytesRead++;
               return fileReader.read();
           }

           @Override
           public int read(byte[] buffer,int offSet, int length) throws IOException{
               if(totalBytesRead>=rangeLength){
                   fileReader.close();
                   return -1;

               }
               long remainingBytes =rangeLength -totalBytesRead;

               int bytesToRead =(int) Math.min(length,remainingBytes);

               int bytesActuallyRead =fileReader.read(buffer,offSet,bytesToRead);

               if(bytesActuallyRead > 0){
                   totalBytesRead+=bytesActuallyRead;
               }
               if(totalBytesRead >= rangeLength){
                   fileReader.close();
               }
               return bytesActuallyRead;
           }

           @Override
           public void close() throws IOException{
               fileReader.close();
           }
       };

       return new InputStreamResource(partialContentStream){
           @Override
           public long contentLength(){
               return rangeLength;
           }
       };
   }

  public static Resource createFullResource(Path filePath) throws IOException{
        Resource  resource=new UrlResource(filePath.toUri());
        if(!resource.exists() || !resource.isReadable()){
            throw new IOException("File not found or not readable:"+filePath);
        }
         return resource;
    }


}
