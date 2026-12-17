package org.project.model;

public class WordDocument extends Document{

    public WordDocument(int id ,String name , String filepath){
        super(id ,name ,filepath);
    }
    @Override
    public String getType(){
        return "Word";
    }
}
