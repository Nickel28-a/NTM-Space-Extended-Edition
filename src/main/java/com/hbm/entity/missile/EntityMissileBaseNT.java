package com.hbm.entity.missile;

import com.hbm.entity.logic.IChunkLoader;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.util.ParticleUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;

import java.util.List;

/**
 * Compatibility shell for NTM-Extended 3.x, where the legacy CE missile base was removed.
 */
public abstract class EntityMissileBaseNT extends EntityThrowable implements IChunkLoader {

    public int startX;
    public int startZ;
    public int targetX;
    public int targetZ;
    public double velocity;
    public double decelY;
    public double accelXZ;
    public boolean isCluster;
    public int health = 50;

    protected EntityLivingBase thrower;
    private ForgeChunkManager.Ticket loaderTicket;

    public EntityMissileBaseNT(World world) {
        super(world);
        this.ignoreFrustumCheck = true;
    }

    public EntityMissileBaseNT(World world, float x, float y, float z, int targetX, int targetZ) {
        super(world, x, y, z);
        this.ignoreFrustumCheck = true;
        this.startX = (int) x;
        this.startZ = (int) z;
        this.targetX = targetX;
        this.targetZ = targetZ;
        this.motionY = 2.0D;
    }

    public abstract ItemStack getMissileItemForInfo();

    public void setThrower(EntityLivingBase thrower) {
        this.thrower = thrower;
    }

    public EntityLivingBase getThrower() {
        return this.thrower;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if(!this.isDead) {
            spawnContrail();
        }

        if(!this.world.isRemote && this.health <= 0) {
            killMissile();
        }
    }

    protected double motionMult() {
        return 1.0D;
    }

    public boolean doesImpactEntities() {
        return true;
    }

    public boolean hasPropulsion() {
        return true;
    }

    protected void spawnContrail() {
    }

    protected void spawnControlWithOffset(double x, double y, double z) {
        double speed = Math.max(0.2D, motionMult() * 0.25D);
        ParticleUtil.spawnGasFlame(
                this.world,
                this.posX + x,
                this.posY + y,
                this.posZ + z,
                -this.motionX * speed,
                -this.motionY * speed,
                -this.motionZ * speed
        );
    }

    protected float getContrailScale() {
        return 1.0F;
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.startX = nbt.getInteger("startX");
        this.startZ = nbt.getInteger("startZ");
        this.targetX = nbt.getInteger("targetX");
        this.targetZ = nbt.getInteger("targetZ");
        this.velocity = nbt.getDouble("velocity");
        this.decelY = nbt.getDouble("decelY");
        this.accelXZ = nbt.getDouble("accelXZ");
        this.isCluster = nbt.getBoolean("isCluster");
        this.health = nbt.hasKey("health") ? nbt.getInteger("health") : this.health;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setInteger("startX", this.startX);
        nbt.setInteger("startZ", this.startZ);
        nbt.setInteger("targetX", this.targetX);
        nbt.setInteger("targetZ", this.targetZ);
        nbt.setDouble("velocity", this.velocity);
        nbt.setDouble("decelY", this.decelY);
        nbt.setDouble("accelXZ", this.accelXZ);
        nbt.setBoolean("isCluster", this.isCluster);
        nbt.setInteger("health", this.health);
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if(this.isEntityInvulnerable(source)) {
            return false;
        }
        if(!this.world.isRemote) {
            this.health -= amount;
            if(this.health <= 0) {
                killMissile();
            }
        }
        return true;
    }

    protected void killMissile() {
        this.setDead();
    }

    @Override
    public boolean isInRangeToRenderDist(double distance) {
        return distance < 4096.0D * 4096.0D;
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        onMissileImpact(result);
        if(!this.world.isRemote) {
            this.setDead();
        }
    }

    public abstract void onMissileImpact(RayTraceResult mop);

    public abstract List<ItemStack> getDebris();

    public abstract ItemStack getDebrisRareDrop();

    public void cluster() {
    }

    @Override
    protected float getGravityVelocity() {
        return 0.0F;
    }

    protected float getAirDrag() {
        return 1.0F;
    }

    protected float getWaterDrag() {
        return 1.0F;
    }

    @Override
    public void init(ForgeChunkManager.Ticket ticket) {
        this.loaderTicket = ticket;
    }

    @Override
    public void loadNeighboringChunks(int newChunkX, int newChunkZ) {
    }

    public void loadNeighboringChunks(int newChunkX, int newChunkZ, int oldChunkX, int oldChunkZ) {
    }

    public void clearChunkLoader() {
        if(this.loaderTicket != null) {
            ForgeChunkManager.releaseTicket(this.loaderTicket);
            this.loaderTicket = null;
        }
    }

    @Override
    public void setDead() {
        clearChunkLoader();
        super.setDead();
    }

    protected final void requestChunkLoaderTicketIfNeeded() {
    }

    public void explodeStandard(float radius, int strength, boolean fallout) {
        ExplosionLarge.explode(this.world, this.thrower, this.posX, this.posY, this.posZ, radius, true, false, true);
    }

    public String getTranslationKey() {
        return getMissileItemForInfo().isEmpty() ? "entity.missile" : getMissileItemForInfo().getTranslationKey();
    }

    public int getBlipLevel() {
        return 10;
    }

    public boolean canBeSeenBy(Object radar) {
        return true;
    }

    public boolean paramsApplicable(Object params) {
        return true;
    }

    public boolean suppliesRedstone(Object params) {
        return false;
    }
}
