package com.example.cms.content.domain;
import jakarta.persistence.*; import java.time.Instant; import java.util.ArrayList; import java.util.List;
@Entity @Table(name="contents")
public class Content {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false) private String title;
  @Column(length=4000) private String description;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private ContentType type;
  private String language; private Integer durationSeconds; private Instant publishDate; private String category;
  @OneToMany(mappedBy="content", cascade=CascadeType.ALL, orphanRemoval=true) private List<ContentAsset> assets=new ArrayList<>();
  @Version private long version;
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getTitle(){return title;} public void setTitle(String t){this.title=t;}
  public String getDescription(){return description;} public void setDescription(String d){this.description=d;}
  public ContentType getType(){return type;} public void setType(ContentType t){this.type=t;}
  public String getLanguage(){return language;} public void setLanguage(String l){this.language=l;}
  public Integer getDurationSeconds(){return durationSeconds;} public void setDurationSeconds(Integer d){this.durationSeconds=d;}
  public Instant getPublishDate(){return publishDate;} public void setPublishDate(Instant p){this.publishDate=p;}
  public String getCategory(){return category;} public void setCategory(String c){this.category=c;}
  public java.util.List<ContentAsset> getAssets(){return assets;} public void setAssets(java.util.List<ContentAsset>a){this.assets=a;}
}
