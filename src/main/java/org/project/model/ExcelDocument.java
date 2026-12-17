package org.project.model;

public class ExcelDocument extends Document{

    public ExcelDocument(int id,String name, String filePath){
        super(id,name,filePath);
    }

    @Override
    public String getType(){
        return "Excel";
    }
}
