package dev.azurite.spigot.utils;

import net.minecraft.server.AxisAlignedBB;
import net.minecraft.server.BoundingBox;
import net.minecraft.server.MovingObjectPosition;
import net.minecraft.server.Vec3D;

/*
Interpolation Tracking by Beanes for fun
This kinda replicates the client code player interpolation so we can have "more" accurate hit detection for projectiles
Its ofcourse not entirely accurate due to latency and other related issues (we don't know when the client exactly ticks)
We use the server tick as interpolation tick + on collision we also check if possible the next interpolation tick
 */

public class InterpolationData {
    public double currentX, currentY, currentZ;
    public double targetX, targetY, targetZ;
    private int interpolationTicks;

    public InterpolationData(double currentX, double currentY, double currentZ) {
        this.currentX = currentX;
        this.currentY = currentY;
        this.currentZ = currentZ;
    }

    public void tick() {
        if (this.interpolationTicks > 0) {
            double newX = this.currentX + (this.targetX - this.currentX) / (double)this.interpolationTicks;
            double newY = this.currentY + (this.targetY - this.currentY) / (double)this.interpolationTicks;
            double newZ = this.currentZ + (this.targetZ - this.currentZ) / (double)this.interpolationTicks;

            this.currentX = newX;
            this.currentY = newY;
            this.currentZ = newZ;

            interpolationTicks--;
        }
    }

    public void setNewTarget(double x, double y, double z) {
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
        this.interpolationTicks = 3;
    }

    private AxisAlignedBB getCurrentInterpolationBox() {
        float f = 0.6F / 2.0F;
        float f1 = 1.8F;
        return new AxisAlignedBB(this.currentX - f, this.currentY, this.currentZ - f, this.currentX + f, this.currentY + f1, this.currentZ + f);
    }

    private AxisAlignedBB getNextInterpolationBoxIfPossible() {
        double newX = this.currentX + (this.targetX - this.currentX) / (double)this.interpolationTicks;
        double newY = this.currentY + (this.targetY - this.currentY) / (double)this.interpolationTicks;
        double newZ = this.currentZ + (this.targetZ - this.currentZ) / (double)this.interpolationTicks;

        float f = 0.6F / 2.0F;
        float f1 = 1.8F;
        return new AxisAlignedBB(newX - f, newY, newZ - f, newX + f, newY + f1, newZ + f);
    }

    public double attemptCollision(Vec3D startPoint, Vec3D endPoint, double raySize) {
        AxisAlignedBB currentInterpolationBox = getCurrentInterpolationBox().grow(raySize, raySize, raySize);

        double currentDist = attemptCollision(startPoint, endPoint, currentInterpolationBox);

        if (currentDist == Double.MIN_VALUE) {
            return Double.MIN_VALUE;
        }

        AxisAlignedBB nextInterpolationBox = interpolationTicks > 0 ? getNextInterpolationBoxIfPossible().grow(raySize, raySize, raySize) : null;

        if (nextInterpolationBox == null) {
            return currentDist;
        }

        double nextDist = attemptCollision(startPoint, endPoint, nextInterpolationBox);

        return Math.min(currentDist, nextDist);
    }

    private double attemptCollision(Vec3D startPoint, Vec3D endPoint, AxisAlignedBB box) {
        if (box.a(startPoint)) {
            return Double.MIN_VALUE;
        } else {
            MovingObjectPosition rayResult = box.a(startPoint, endPoint);
            if (rayResult != null) {
                return startPoint.distanceSquared(rayResult.pos);
            }
        }

        return Double.MAX_VALUE;
    }
}
