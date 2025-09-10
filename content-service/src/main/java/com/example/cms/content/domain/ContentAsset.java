package com.example.cms.content.domain;
import jakarta.persistence.*; import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity @Table(name="content_assets")
public class ContentAsset {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="content_id") @JsonIgnore private Content content;
  @Enumerated(EnumType.STRING) private AssetType assetType;
  @Column(nullable=false) private String objectKey; private String mimeType;
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public Content getContent(){return content;} public void setContent(Content c){this.content=c;}
  public AssetType getAssetType(){return assetType;} public void setAssetType(AssetType a){this.assetType=a;}
  public String getObjectKey(){return objectKey;} public void setObjectKey(String k){this.objectKey=k;}
  public String getMimeType(){return mimeType;} public void setMimeType(String m){this.mimeType=m;}
}
