package net.minecraft.server;

import com.google.common.collect.Lists;

import java.util.Iterator;
import java.util.List;

public class CombatTracker {
    private final List<CombatEntry> a = Lists.newArrayList();
    private final EntityLiving b;
    private int c;
    private int d;
    private int e;
    private boolean f;
    private boolean g;
    private String h;

    public CombatTracker(EntityLiving var1) {
        this.b = var1;
    }

    public void a() {
        j();
        if (b.k_()) {
            Block var1 = b.world.getType(MathHelper.floor(b.locX), MathHelper.floor(b.getBoundingBox().b), MathHelper.floor(b.locZ)).getBlock();
            if (var1 == Blocks.LADDER) {
                h = "ladder";
            } else if (var1 == Blocks.VINE) {
                h = "vines";
            }
        } else if (b.V()) {
            h = "water";
        }
    }

    public void a(DamageSource var1, float var2, float var3) {
        this.g();
        this.a();
        CombatEntry var4 = new CombatEntry(var1, this.b.ticksLived, var2, var3, this.h, this.b.fallDistance);
        this.a.add(var4);
        this.c = this.b.ticksLived;
        this.g = true;
        if (var4.f() && !this.f && this.b.isAlive()) {
            this.f = true;
            this.d = this.b.ticksLived;
            this.e = this.d;
            this.b.enterCombat();
        }

    }

    public IChatBaseComponent b() {
        if (this.a.isEmpty()) {
            return new ChatMessage("death.attack.generic", this.b.getScoreboardDisplayName());
        } else {
            CombatEntry var1 = this.i();
            CombatEntry var2 = this.a.get(this.a.size() - 1);
            IChatBaseComponent var4 = var2.h();
            Entity var5 = var2.a().getEntity();
            IChatBaseComponent var3;
            if (var1 != null && var2.a() == DamageSource.FALL) {
                IChatBaseComponent var6 = var1.h();
                if (var1.a() != DamageSource.FALL && var1.a() != DamageSource.OUT_OF_WORLD) {
                    if (var6 == null || var6.equals(var4)) {
                        if (var4 != null) {
                            ItemStack var9 = var5 instanceof EntityLiving ? ((EntityLiving) var5).bA() : null;
                            if (var9 != null && var9.hasName()) {
                                var3 = new ChatMessage("death.fell.finish.item", this.b.getScoreboardDisplayName(), var4, var9.C());
                            } else {
                                var3 = new ChatMessage("death.fell.finish", this.b.getScoreboardDisplayName(), var4);
                            }
                        } else {
                            var3 = new ChatMessage("death.fell.killer", this.b.getScoreboardDisplayName());
                        }
                    } else {
                        Entity var7 = var1.a().getEntity();
                        ItemStack var8 = var7 instanceof EntityLiving ? ((EntityLiving) var7).bA() : null;
                        if (var8 != null && var8.hasName()) {
                            var3 = new ChatMessage("death.fell.assist.item", this.b.getScoreboardDisplayName(), var6, var8.C());
                        } else {
                            var3 = new ChatMessage("death.fell.assist", this.b.getScoreboardDisplayName(), var6);
                        }
                    }
                } else {
                    var3 = new ChatMessage("death.fell.accident." + this.a(var1), this.b.getScoreboardDisplayName());
                }
            } else {
                var3 = var2.a().getLocalizedDeathMessage(this.b);
            }

            return var3;
        }
    }

    public EntityLiving c() {
        EntityLiving var1 = null;
        EntityHuman var2 = null;
        float var3 = 0.0F;
        float var4 = 0.0F;
        Iterator<CombatEntry> var5 = this.a.iterator();

        while (true) {
            CombatEntry var6;
            do {
                do {
                    if (!var5.hasNext()) {
                        if (var2 != null && var4 >= var3 / 3.0F) {
                            return var2;
                        }

                        return var1;
                    }

                    var6 = var5.next();
                    if (var6.a().getEntity() instanceof EntityHuman && (var2 == null || var6.c() > var4)) {
                        var4 = var6.c();
                        var2 = (EntityHuman) var6.a().getEntity();
                    }
                } while (!(var6.a().getEntity() instanceof EntityLiving));
            } while (var1 != null && !(var6.c() > var3));

            var3 = var6.c();
            var1 = (EntityLiving) var6.a().getEntity();
        }
    }

    private CombatEntry i() {
        CombatEntry var1 = null;
        CombatEntry var2 = null;
        byte var3 = 0;
        float var4 = 0.0F;

        for (int var5 = 0; var5 < this.a.size(); ++var5) {
            CombatEntry var6 = this.a.get(var5);
            CombatEntry var7 = var5 > 0 ? this.a.get(var5 - 1) : null;
            if ((var6.a() == DamageSource.FALL || var6.a() == DamageSource.OUT_OF_WORLD) && var6.i() > 0.0F && (var1 == null || var6.i() > var4)) {
                if (var5 > 0) {
                    var1 = var7;
                } else {
                    var1 = var6;
                }

                var4 = var6.i();
            }

            if (var6.g() != null && (var2 == null || var6.c() > (float) var3)) {
                var2 = var6;
            }
        }

        if (var4 > 5.0F && var1 != null) {
            return var1;
        } else {
            return null;
        }
    }

    private String a(CombatEntry var1) {
        return var1.g() == null ? "generic" : var1.g();
    }

    public int f() {
        return f ? b.ticksLived - d : e - d;
    }

    private void j() {
        h = null;
    }

    public void g() {
        int var1 = f ? 300 : 100;
        if (g && (!b.isAlive() || b.ticksLived - c > var1)) {
            boolean var2 = f;
            g = false;
            f = false;
            e = b.ticksLived;
            if (var2) {
                this.b.exitCombat();
            }

            a.clear();
        }

    }

    public EntityLiving h() {
        return this.b;
    }
}
