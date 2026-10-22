# Closet Canvas 服饰 PNG 素材

共 391 张透明背景 PNG，按以下文件夹分类：

| 文件夹 | 数量 | 内容 |
| --- | ---: | --- |
| Tops | 105 | 上衣、衬衫、毛衣、外套；编号 194 的薄荷绿亮片吊带按确认归在这里 |
| Bottoms | 63 | 长裤、短裤、半身裙 |
| Dresses | 0 | 这批素材中没有确认归为连衣裙的单件，保留空文件夹供后续添加 |
| Shoes | 55 | 鞋子，通常一双合为一张 |
| Accessories | 168 | 包、帽子、围巾、眼镜、腰带、手表、首饰等 |

文件名的 `src数字` 对应原始 JPG 名称末尾的编号（148-200）。`manifest.csv` 记录每张 PNG 的分类、来源和尺寸。相机、香水、雪茄、耳机、书本等非穿戴道具未收录。

## 放进 Android Studio

可以将这五个分类文件夹复制到项目的 `app/src/main/assets/wardrobe/` 下。Java 代码可以通过 `getAssets().open("wardrobe/Tops/src149_01.png")` 读取；需要显示图片时可用 `BitmapFactory.decodeStream(...)`。`assets` 文件夹不存在时，可在 `app/src/main/` 下新建。

这些素材由拼图参考图经过 AI 辅助抠图和单件重建，透明背景已检查，但复杂纹样、标签和品牌细节不保证与原图逐像素一致。公开发布前请再核对图片的使用授权。原始 JPG 和 ZIP 未修改。
