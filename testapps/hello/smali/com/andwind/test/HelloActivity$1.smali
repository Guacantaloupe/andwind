.class public Lcom/andwind/test/HelloActivity$1;
.super Ljava/lang/Object;
.implements Ljava/lang/Runnable;

.field private final this$0:Lcom/andwind/test/HelloActivity;

.method public constructor <init>(Lcom/andwind/test/HelloActivity;)V
    .locals 0
    iput-object p1, p0, Lcom/andwind/test/HelloActivity$1;->this$0:Lcom/andwind/test/HelloActivity;
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public run()V
    .locals 2
    const-string v0, "AndwindHello"
    const-string v1, "Handler: 3s \u5230\u671f\uff0c\u6d88\u606f\u5faa\u73af\u6b63\u5e38"
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    return-void
.end method
