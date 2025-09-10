package com.example.cms.search.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field; import org.springframework.data.elasticsearch.annotations.FieldType;
import java.time.Instant; import java.util.List;
@Document(indexName="contents")
public class ContentDocument {
  @Id private Long id;
  @Field(type=FieldType.Text) private String title;
  @Field(type=FieldType.Text) private String description;
  @Field(type=FieldType.Keyword) private String type;
  @Field(type=FieldType.Keyword) private String language;
  @Field(type=FieldType.Integer) private Integer durationSeconds;
  @Field(type=FieldType.Date) private Instant publishDate;
  @Field(type=FieldType.Keyword) private String category;
  @Field(type=FieldType.Keyword) private List<String> assetKeys;
  public ContentDocument(){}
  public ContentDocument(Long id,String title,String description,String type,String language,Integer durationSeconds,Instant publishDate,String category,List<String>assetKeys){
    this.id=id; this.title=title; this.description=description; this.type=type; this.language=language; this.durationSeconds=durationSeconds; this.publishDate=publishDate; this.category=category; this.assetKeys=assetKeys;
  }
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getTitle(){return title;} public void setTitle(String s){this.title=s;}
  public String getDescription(){return description;} public void setDescription(String s){this.description=s;}
  public String getType(){return type;} public void setType(String s){this.type=s;}
  public String getLanguage(){return language;} public void setLanguage(String s){this.language=s;}
  public Integer getDurationSeconds(){return durationSeconds;} public void setDurationSeconds(Integer s){this.durationSeconds=s;}
  public Instant getPublishDate(){return publishDate;} public void setPublishDate(Instant d){this.publishDate=d;}
  public String getCategory(){return category;} public void setCategory(String c){this.category=c;}
  public java.util.List<String> getAssetKeys(){return assetKeys;} public void setAssetKeys(java.util.List<String>a){this.assetKeys=a;}
}
