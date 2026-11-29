.class public Lcom/andwind/test/HelloActivity$2;
.super Ljava/lang/Object;
.implements Ljava/lang/Runnable;

.field private final this$0:Lcom/andwind/test/HelloActivity;

.method public constructor <init>(Lcom/andwind/test/HelloActivity;)V
    .locals 0
    iput-object p1, p0, Lcom/andwind/test/HelloActivity$2;->this$0:Lcom/andwind/test/HelloActivity;
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public run()V
    .locals 2
    const-string v0, "AndwindHello"
    const-string v1, "Handler: 5s \u5230\u671f\uff0c\u6d4b\u8bd5\u7ed3\u675f\u9000\u51fa"
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    const/4 v0, 0x0
    invoke-static {v0}, Ljava/lang/System;->exit(I)V

    return-void
.end method
