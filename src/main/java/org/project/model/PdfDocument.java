package org.project.model;

public class PdfDocument extends Document{

        public PdfDocument(int id ,String name ,String filepath){
            super(id,name,filepath);
        }
        @Override
        public String getType(){
            return "PDF";
        }
}
