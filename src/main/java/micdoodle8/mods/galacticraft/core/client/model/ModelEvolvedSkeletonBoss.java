/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.entities.EntitySkeletonBoss;

public class ModelEvolvedSkeletonBoss extends ModelBase
{

    private static final float PI = (float) Math.PI;
    public static final float SCALE = 1.2F;
    private static final float BLOCK = 16.0F / SCALE;
    private static final float GROUND = 24.0F;
    /** Share of a stride during which a foot is on the ground. */
    private static final float DUTY = 0.56F;
    private static final float REACH = 9.0F;
    private static final float STRIDE = 2.0F * REACH / DUTY / BLOCK;

    private final List<Bone> bones = new ArrayList<>();
    private final Map<Entity, Motion> motions = new WeakHashMap<>();

    private final Bone pelvis, spine, chest, head, jaw;
    private final Arm left, right;
    private final Leg legLeft, legRight;

    private static final class Motion
    {

        private float age;
        private float[] now;

        private float ease(int i, float to, float k)
        {
            return this.now[i] += (to - this.now[i]) * k;
        }
    }

    /** x, y, z and the turns are offsets from the joint's resting place. */
    private final class Bone extends ModelRenderer
    {

        private final Bone parent;
        private final float atX, atY, atZ;
        private final float homeX, homeY, homeZ;
        private float x, y, z, rx, ry, rz;

        private Bone(Bone parent, float atX, float atY, float atZ)
        {
            super(ModelEvolvedSkeletonBoss.this);
            this.parent = parent;
            this.atX = atX;
            this.atY = atY;
            this.atZ = atZ;
            this.homeX = parent == null ? atX : atX - parent.atX;
            this.homeY = parent == null ? atY : atY - parent.atY;
            this.homeZ = parent == null ? atZ : atZ - parent.atZ;
            this.setRotationPoint(this.homeX, this.homeY, this.homeZ);
            bones.add(this);
        }

        private ModelRenderer box(int u, int v, boolean mirrored, float x, float y, float z, int w, int h, int d)
        {
            ModelRenderer part = new ModelRenderer(ModelEvolvedSkeletonBoss.this, u, v);
            part.mirror = mirrored;
            part.addBox(x - this.atX, y - this.atY, z - this.atZ, w, h, d);
            this.addChild(part);
            return part;
        }

        private void turn(float rx, float ry, float rz)
        {
            this.rx += rx;
            this.ry += ry;
            this.rz += rz;
        }

        private void to(float much, float rx, float ry, float rz)
        {
            this.rx += (rx - this.rx) * much;
            this.ry += (ry - this.ry) * much;
            this.rz += (rz - this.rz) * much;
        }

        /** The same point, seen from this joint. */
        private double[] inside(double[] point)
        {
            double[] p = this.parent == null ? point : this.parent.inside(point);
            double px = p[0] - this.homeX - this.x, py = p[1] - this.homeY - this.y, pz = p[2] - this.homeZ - this.z;
            double c = Math.cos(this.rz), s = Math.sin(this.rz);
            double x1 = px * c + py * s, y1 = py * c - px * s;
            c = Math.cos(this.ry);
            s = Math.sin(this.ry);
            double x2 = x1 * c - pz * s, z2 = pz * c + x1 * s;
            c = Math.cos(this.rx);
            s = Math.sin(this.rx);
            return new double[] {x2, y1 * c + z2 * s, z2 * c - y1 * s};
        }

        private void place()
        {
            this.rotationPointX = this.homeX + this.x;
            this.rotationPointY = this.homeY + this.y;
            this.rotationPointZ = this.homeZ + this.z;
            this.rotateAngleX = this.rx;
            this.rotateAngleY = this.ry;
            this.rotateAngleZ = this.rz;
        }
    }

    /** side is 1 for the left arm and -1 for the right. */
    private final class Arm
    {

        private static final float UPPER = 10.0F, LOWER = 12.0F;

        private final Bone shoulder, elbow, wrist, bow;
        private final float side;
        private float spin;

        private Arm(float side)
        {
            this.side = side;
            float edge = side > 0.0F ? 7.0F : -10.0F;
            this.shoulder = new Bone(chest, 8.0F * side, -20.0F, 5.0F);
            this.shoulder.box(56, 33, true, edge, -22.0F, 3.5F, 3, 12, 3);
            this.elbow = new Bone(this.shoulder, 8.0F * side, -10.0F, 5.0F);
            this.elbow.box(56, 45, true, edge, -10.0F, 3.5F, 3, 12, 3);
            chest.addChild(this.shoulder);
            this.shoulder.addChild(this.elbow);
            this.wrist = new Bone(this.elbow, 8.5F * side, 2.0F, 5.0F);
            this.bow = new Bone(this.wrist, 8.5F * side, 2.0F, 5.0F);
        }

        /** Raised forwards, out to the side, turned inwards, bent at the elbow. */
        private void to(float much, float raise, float out, float in, float bend)
        {
            this.shoulder.to(much, -raise, in * this.side, -out * this.side);
            this.elbow.to(much, -bend, 0.0F, 0.0F);
        }

        /** Puts the hand on a point of the model. */
        private void reach(float much, double... point)
        {
            double[] p = chest.inside(point);
            double dx = p[0] - this.shoulder.homeX, dy = p[1] - this.shoulder.homeY, dz = p[2] - this.shoulder.homeZ;
            double flat = Math.hypot(dx, dz);
            double far = Math.max(LOWER - UPPER + 1.0F, Math.min(UPPER + LOWER - 0.05F, Math.hypot(flat, dy)));
            double bend = Math.PI - corner(UPPER, LOWER, far);
            this.shoulder.to(much, (float) (corner(UPPER, far, LOWER) - Math.atan2(flat, dy)), (float) Math.atan2(-dx, -dz), 0.0F);
            this.elbow.to(much, (float) -bend, 0.0F, 0.0F);
        }

        /** Holds the bow out towards the target. The arm comes in at an angle, the bow points there all the same. */
        private void aim(float much, float far, float yaw, float pitch, float raised)
        {
            double fx = -Math.sin(yaw) * Math.cos(pitch), fy = Math.sin(pitch), fz = -Math.cos(yaw) * Math.cos(pitch);
            double x = 6.5D * this.side * Math.cos(yaw) + pelvis.x, y = -19.0D + pelvis.y - raised, z = 3.0D - 6.5D * this.side * Math.sin(yaw) + pelvis.z;
            this.reach(much, x + fx * far, y + fy * far, z + fz * far);
            double[] a = chest.inside(new double[] {x, y, z}), b = chest.inside(new double[] {x + fx, y + fy, z + fz});
            double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
            this.wrist.rx = -much * (this.shoulder.rx + this.elbow.rx);
            this.bow.ry = much * ((float) Math.atan2(-dx, -dz) - this.shoulder.ry);
            this.bow.rx = much * (float) -Math.atan2(Math.hypot(dx, dz), dy);
        }
    }

    private final class Leg
    {

        private static final float LENGTH = 13.0F;

        private final Bone thigh, shin;
        private final Bone sole = new Bone(null, 0.0F, 0.0F, 0.0F);

        private Leg(float x, float edge, boolean mirrored)
        {
            this.thigh = new Bone(null, x, 0.0F, 5.0F);
            this.thigh.box(56, 33, mirrored, edge, 0.0F, 3.5F, 3, 13, 3);
            this.shin = new Bone(this.thigh, x, LENGTH, 5.0F);
            this.shin.box(56, 46, mirrored, edge, LENGTH, 3.5F, 3, 13, 3);
            this.thigh.addChild(this.shin);
        }

        private void walk(float phase, float much)
        {
            float p = phase - MathHelper.floor(phase);
            if (p < DUTY)
            {
                this.sole.z += much * REACH * (2.0F * p / DUTY - 1.0F);
                return;
            }
            float q = (p - DUTY) / (1.0F - DUTY);
            this.sole.z += much * REACH * (1.0F - 2.0F * ramp(q, 0.0F, 1.0F));
            this.sole.y -= much * 5.0F * MathHelper.sin(q * PI);
        }

        private void solve()
        {
            this.thigh.x = pelvis.x;
            this.thigh.y = pelvis.y;
            this.thigh.z = pelvis.z;
            double down = GROUND + this.sole.y - pelvis.y, back = this.sole.z - pelvis.z;
            double far = Math.max(1.0F, Math.min(2.0F * LENGTH - 0.01F, Math.hypot(down, back)));
            double bend = Math.acos(far / (2.0F * LENGTH));
            this.thigh.rx = (float) (Math.atan2(back, down) - bend);
            this.shin.rx = (float) (2.0D * bend);
            this.thigh.rz = this.sole.rz;
        }
    }

    public ModelEvolvedSkeletonBoss()
    {
        this.textureWidth = 128;
        this.textureHeight = 128;

        this.pelvis = new Bone(null, 0.0F, 0.0F, 5.0F);
        this.pelvis.box(32, 19, false, -6.0F, -2.0F, 2.0F, 12, 5, 5);
        this.spine = new Bone(this.pelvis, 0.0F, -2.0F, 6.0F);
        this.spine.box(32, 46, false, -1.5F, -11.0F, 5.0F, 3, 9, 2);
        this.pelvis.addChild(this.spine);
        this.chest = new Bone(this.spine, 0.0F, -11.0F, 6.0F);
        this.chest.box(32, 33, false, -1.5F, -24.0F, 5.0F, 3, 13, 2);
        this.chest.box(0, 0, false, -1.5F, -21.0F, 1.0F, 3, 9, 1);
        this.spine.addChild(this.chest);
        for (int row = 0; row < 4; row++)
        {
            this.ribs(-22.0F + 3.0F * row, 1.0F);
            this.ribs(-22.0F + 3.0F * row, -1.0F);
        }
        this.head = new Bone(this.chest, 0.0F, -24.0F, 6.0F);
        this.head.box(0, 16, false, -4.0F, -32.0F, 0.0F, 8, 6, 8);
        this.chest.addChild(this.head);
        this.jaw = new Bone(this.head, 0.0F, -26.0F, 7.0F);
        this.jaw.box(0, 72, false, -4.0F, -26.0F, 0.0F, 8, 2, 8);
        this.head.addChild(this.jaw);
        this.left = new Arm(1.0F);
        this.right = new Arm(-1.0F);
        this.legLeft = new Leg(5.5F, 4.0F, false);
        this.legRight = new Leg(-5.5F, -7.0F, true);
    }

    private void ribs(float y, float side)
    {
        float edge = side > 0.0F ? -1.0F : 0.0F;
        this.rib(y, side, edge, -6.0F, 7.0F, 0.0F);
        this.rib(y, side, edge, 0.0F, 2.0F, -side * Constants.halfPI);
        this.rib(y, side, edge, 0.0F, 7.0F, -side * Constants.halfPI);
    }

    private void rib(float y, float side, float x, float z, float atZ, float turn)
    {
        ModelRenderer rib = new ModelRenderer(this, 0, 0);
        rib.addBox(x, 0.0F, z, 1, 2, 6);
        rib.setRotationPoint(7.0F * side - this.chest.atX, y - this.chest.atY, atZ - this.chest.atZ);
        rib.rotateAngleY = turn;
        this.chest.addChild(rib);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, float scale)
    {
        this.pelvis.render(scale);
        this.legLeft.thigh.render(scale);
        this.legRight.thigh.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity)
    {
        for (Bone b : this.bones)
        {
            b.x = b.y = b.z = b.rx = b.ry = b.rz = 0.0F;
        }
        this.left.spin = this.right.spin = 0.0F;
        EntitySkeletonBoss boss = (EntitySkeletonBoss) entity;
        float partial = age - boss.ticksExisted;
        float yaw = MathHelper.clamp(MathHelper.wrapDegrees(headYaw), -75.0F, 75.0F) / Constants.RADIANS_TO_DEGREES;
        float pitch = headPitch / Constants.RADIANS_TO_DEGREES;

        this.stand(age);
        // The game adds four to limbSwing for every block walked.
        this.walk(limbSwing / (4.0F * STRIDE), Math.min(1.0F, limbSwingAmount * 2.5F));
        if (boss.deathTicks > 0)
        {
            this.die(boss.deathTicks + partial);
        } else
        {
            this.head.turn(pitch, yaw, 0.0F);
            if (boss.holding)
            {
                this.hold(age - boss.grabStart, yaw);
            } else if (age - boss.throwStart < 20.0F)
            {
                this.hurl(age - boss.throwStart);
            } else if (boss.showingOff)
            {
                this.showOff(age - boss.showStart, yaw, pitch);
            } else
            {
                this.shoot(boss, age, yaw, pitch);
            }
            if (boss.hurtTime > 0)
            {
                this.flinch(MathHelper.sin((boss.hurtTime - partial) / boss.maxHurtTime * PI), boss.ticksExisted - boss.hurtTime);
            }
            this.head.rx -= (this.spine.rx + this.chest.rx) * 0.85F;
        }
        this.ease(this.motions.computeIfAbsent(entity, e -> new Motion()), age);
        this.legLeft.solve();
        this.legRight.solve();
        for (Bone b : this.bones)
        {
            b.place();
        }
        this.left.bow.rotateAngleX += this.left.spin;
        this.right.bow.rotateAngleX += this.right.spin;
    }

    /** Every boss glides towards its pose on its own, so one movement flows into the next. */
    private void ease(Motion m, float age)
    {
        float passed = age - m.age;
        boolean fresh = m.now == null || passed < 0.0F || passed > 20.0F;
        float k = fresh ? 1.0F : 1.0F - (float) Math.exp(-0.65F * passed);
        m.age = age;
        if (m.now == null)
        {
            m.now = new float[this.bones.size() * 6];
        }
        int i = 0;
        for (Bone b : this.bones)
        {
            b.x = m.ease(i++, b.x, k);
            b.y = m.ease(i++, b.y, k);
            b.z = m.ease(i++, b.z, k);
            b.rx = m.ease(i++, b.rx, k);
            b.ry = m.ease(i++, b.ry, k);
            b.rz = m.ease(i++, b.rz, k);
        }
    }

    private void stand(float age)
    {
        float breath = MathHelper.sin(age * 0.09F);
        float shift = MathHelper.sin(age * 0.023F);
        this.pelvis.y = -0.9F + breath * 0.25F;
        this.pelvis.x = shift * 0.8F;
        this.spine.turn(0.09F + breath * 0.012F, 0.0F, -shift * 0.03F);
        this.chest.turn(0.12F + breath * 0.03F, 0.0F, shift * 0.02F);
        this.head.turn(0.0F, MathHelper.sin(age * 0.037F) * 0.07F, shift * 0.05F);
        this.jaw.rx = 0.05F + 0.04F * breath;
        this.left.to(1.0F, 0.12F, 0.13F + breath * 0.025F, 0.1F, 0.4F);
        this.right.to(1.0F, 0.18F, 0.13F + breath * 0.025F, 0.1F, 0.5F);
        this.legLeft.sole.z = -2.0F;
        this.legRight.sole.z = 2.0F;
    }

    private void walk(float phase, float much)
    {
        this.legLeft.sole.z -= this.legLeft.sole.z * much;
        this.legRight.sole.z -= this.legRight.sole.z * much;
        this.legLeft.walk(phase, much);
        this.legRight.walk(phase + 0.5F, much);
        // 1 when the left foot comes down.
        float stride = wave(phase + 0.25F);
        this.pelvis.y += much * (1.9F + 0.9F * wave(2.0F * phase + 0.15F));
        this.pelvis.x += much * 1.2F * wave(phase);
        this.pelvis.ry += much * 0.12F * stride;
        this.spine.turn(much * 0.06F, 0.0F, much * 0.05F * wave(phase));
        this.chest.turn(much * 0.08F, -much * 0.26F * stride, much * 0.04F * wave(phase));
        this.head.turn(0.0F, much * 0.14F * stride, -much * 0.08F * wave(phase));
        this.left.shoulder.rx += much * 0.5F * stride;
        this.left.elbow.rx -= much * (0.15F - 0.2F * stride);
        this.right.shoulder.rx -= much * 0.3F * stride;
        this.right.elbow.rx -= much * (0.15F + 0.12F * stride);
    }

    /** One bow after the other, like a pair of revolvers. */
    private void shoot(EntitySkeletonBoss boss, float age, float yaw, float pitch)
    {
        float t = age - boss.drawStart, since = age - boss.shotTick;
        float much = boss.drawing ? 1.0F : 1.0F - ramp(since, 12.0F, 22.0F);
        if (much <= 0.0F)
        {
            return;
        }
        float pull = boss.drawing ? ramp(t, 3.0F, 12.0F) : 0.0F;
        float kick = pulse(since, 0.0F, 1.0F, 2.0F, 9.0F);
        Arm next = this.arm(boss.shots), last = this.arm(boss.shots + 1);
        float twist = 0.16F * pull * next.side - 0.28F * kick * last.side;
        this.legLeft.sole.z += 5.0F * much;
        this.legRight.sole.z -= 4.0F * much;
        this.pelvis.y += much * (0.9F + 0.8F * pull);
        this.spine.to(much, 0.03F - 0.06F * kick, -0.4F * twist, 0.0F);
        this.chest.to(much, 0.05F - 0.1F * kick, -twist, 0.0F);
        this.head.ry += much * 1.4F * twist;
        this.head.rz += 0.09F * pull * next.side;
        this.jaw.rx += 0.4F * kick;
        next.aim(much, 18.0F - 5.0F * pull, yaw, pitch, 1.0F + pull + pull * MathHelper.sin(age * 2.6F) * 0.3F);
        last.aim(much, 18.0F - 5.0F * kick, yaw, pitch - 0.75F * kick, 7.0F * kick - 2.5F * pull);
    }

    private Arm arm(int shot)
    {
        return (shot & 1) == 0 ? this.right : this.left;
    }

    /** Stands there, hands above the bows on his hips, then draws them and whirls them around. */
    private void showOff(float t, float yaw, float pitch)
    {
        float wide = ramp(t, 0.0F, 6.0F);
        this.legLeft.sole.rz = -0.14F * wide;
        this.legRight.sole.rz = 0.14F * wide;
        this.pelvis.y += 0.8F * wide;
        float calm = pulse(t, 0.0F, 6.0F, 27.0F, 29.0F);
        this.spine.to(calm, 0.06F, 0.0F, 0.0F);
        this.chest.to(calm, 0.1F, 0.0F, 0.0F);
        this.head.turn(0.2F * calm, 0.0F, 0.12F * calm);
        this.left.to(calm, -0.1F, 0.42F, 0.0F, 0.45F);
        this.right.to(calm, -0.1F, 0.42F, 0.0F, 0.45F);
        float twitch = pulse(t, 14.0F, 15.0F, 16.0F, 18.0F) + pulse(t, 21.0F, 22.0F, 23.0F, 25.0F);
        this.left.elbow.rx -= 0.16F * twitch;
        this.right.elbow.rx -= 0.16F * twitch;

        float whirl = pulse(t, 27.0F, 29.0F, 57.0F, 61.0F);
        float sway = MathHelper.sin((t - 29.0F) * 0.45F);
        this.spine.to(whirl, -0.03F, 0.06F * sway, 0.0F);
        this.chest.to(whirl, -0.08F, 0.12F * sway, 0.05F * sway);
        this.left.to(whirl, 0.35F + 0.2F * sway, 0.32F, 0.0F, 1.15F);
        this.right.to(whirl, 0.35F - 0.2F * sway, 0.32F, 0.0F, 1.15F);
        this.head.turn(-0.1F * whirl, 0.0F, -0.1F * whirl * sway);
        this.jaw.rx += whirl * (0.25F + 0.2F * MathHelper.sin(t * 1.3F));
        float turns = 5.0F * ramp(t, 29.0F, 59.0F) * 2.0F * PI;
        this.right.spin = -turns;
        this.left.spin = turns;

        float aimed = ramp(t, 57.0F, 61.0F);
        this.legLeft.sole.z += 5.0F * aimed;
        this.legRight.sole.z -= 4.0F * aimed;
        this.left.aim(aimed, 18.0F, yaw, pitch, 0.0F);
        this.right.aim(aimed, 18.0F, yaw, pitch, 0.0F);
    }

    private void hold(float t, float yaw)
    {
        float laugh = pulse(t, 8.0F, 12.0F, 27.0F, 31.0F);
        float back = ramp(t, 30.0F, 38.0F);
        float cackle = laugh * MathHelper.sin(t * 1.3F);
        this.legLeft.sole.z += 5.0F;
        this.legRight.sole.z -= 5.0F;
        this.pelvis.y += 3.0F * pulse(t, 0.0F, 3.0F, 6.0F, 14.0F) + 1.0F * back;
        this.pelvis.z += 1.0F * back;
        this.spine.to(1.0F, -0.04F - 0.08F * back, 0.0F, 0.0F);
        this.chest.to(1.0F, -0.06F - 0.14F * back + 0.03F * cackle, 0.0F, 0.0F);
        this.head.turn(-0.12F * laugh, 0.0F, 0.08F * laugh * MathHelper.sin(t * 0.35F));
        this.jaw.rx += laugh * 0.3F + 0.25F * cackle;
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        double y = GROUND - BLOCK * (0.25D + EntitySkeletonBoss.liftedTo(40.0F - Math.min(t, 40.0F)));
        for (Arm arm : new Arm[] {this.left, this.right})
        {
            double x = 3.5D * arm.side;
            arm.reach(1.0F, -sin * BLOCK + cos * x, y, -cos * BLOCK - sin * x);
        }
    }

    private void hurl(float t)
    {
        float much = pulse(t, 0.0F, 3.0F, 8.0F, 20.0F);
        this.legLeft.sole.z += 9.0F * much;
        this.legRight.sole.z -= 11.0F * much;
        this.pelvis.y += 4.5F * much;
        this.pelvis.z -= 3.0F * much;
        this.spine.to(much, 0.4F, 0.0F, 0.0F);
        this.chest.to(much, 0.4F, 0.0F, 0.0F);
        this.left.to(much, 1.35F, 0.15F, 0.0F, 0.1F);
        this.right.to(much, 1.35F, 0.15F, 0.0F, 0.1F);
        this.jaw.rx += 0.6F * much;
    }

    private void flinch(float much, int hit)
    {
        float side = (hit & 1) == 0 ? 1.0F : -1.0F;
        this.chest.turn(-0.14F * much, 0.12F * side * much, 0.0F);
        this.head.turn(-0.1F * much, 0.15F * side * much, 0.12F * side * much);
        this.jaw.rx += 0.35F * much;
    }

    private void die(float t)
    {
        float reel = pulse(t, 0.0F, 4.0F, 8.0F, 18.0F);
        this.spine.to(reel, -0.2F, 0.1F, 0.0F);
        this.chest.to(reel, -0.3F, 0.2F, 0.0F);
        this.left.to(reel, 0.6F, 1.0F, 0.0F, 0.5F);
        this.right.to(reel, 0.3F, 0.8F, 0.0F, 0.7F);
        this.jaw.rx += 0.6F * reel;

        float down = ramp(t, 10.0F, 24.0F);
        this.pelvis.y += (12.0F - this.pelvis.y) * down;
        this.legLeft.sole.z += (14.0F - this.legLeft.sole.z) * down;
        this.legRight.sole.z += (14.0F - this.legRight.sole.z) * down;
        this.legLeft.sole.y -= 1.5F * down;
        this.legRight.sole.y -= 1.5F * down;
        this.spine.to(down, 0.25F, 0.0F, 0.04F);
        this.chest.to(down, 0.4F, 0.0F, 0.06F);
        this.head.rx += 0.5F * down;
        this.left.to(down, 0.55F, 0.1F, 0.0F, 0.15F);
        this.right.to(down, 0.5F, 0.12F, 0.0F, 0.2F);

        float up = ramp(t, 135.0F, 160.0F);
        this.spine.to(up, -0.18F, 0.0F, 0.0F);
        this.chest.to(up, -0.35F, 0.0F, 0.0F);
        this.head.to(up, -0.6F, 0.0F, 0.0F);
        this.left.to(up, 0.7F, 1.25F, 0.0F, 0.5F);
        this.right.to(up, 0.7F, 1.25F, 0.0F, 0.5F);
        this.jaw.rx += 0.8F * up;

        float rattle = 0.015F * down + 0.09F * ramp(t, 60.0F, 175.0F);
        this.chest.turn(0.0F, rattle * MathHelper.sin(t * 2.3F), rattle * 0.6F * MathHelper.sin(t * 2.9F));
        this.head.turn(rattle * MathHelper.sin(t * 3.1F), 0.0F, rattle * 1.5F * MathHelper.sin(t * 2.7F));
        this.left.shoulder.turn(rattle * 2.0F * MathHelper.sin(t * 2.5F), 0.0F, rattle * MathHelper.sin(t * 3.3F));
        this.right.shoulder.turn(rattle * 2.0F * MathHelper.sin(t * 2.8F), 0.0F, rattle * MathHelper.sin(t * 2.2F));

        float burst = ramp(t, 180.0F, 200.0F);
        this.chest.y -= 5.0F * burst;
        this.head.y -= 12.0F * burst;
        this.head.ry += 2.0F * burst;
        this.left.shoulder.x += 9.0F * burst;
        this.right.shoulder.x -= 9.0F * burst;
    }

    public void postRenderHip(float scale)
    {
        this.pelvis.postRender(scale);
    }

    public void postRenderBow(float scale, boolean leftHand)
    {
        Arm arm = leftHand ? this.left : this.right;
        for (Bone b : new Bone[] {this.pelvis, this.spine, this.chest, arm.shoulder, arm.elbow, arm.wrist, arm.bow})
        {
            b.postRender(scale);
        }
    }

    /** Whether his hands are free and the bows hang on his hips. */
    public static boolean holstered(EntitySkeletonBoss boss, float age)
    {
        float t = age - boss.showStart;
        return boss.holding || age - boss.throwStart < 16.0F || boss.showingOff && t > 5.0F && t < 28.0F;
    }

    /** Which of the pictures of a drawn bow to show, -1 for none. */
    public static int bowStage(EntitySkeletonBoss boss, float age, boolean leftHand)
    {
        float t = age - boss.drawStart;
        boolean waits = (boss.shots & 1) == (leftHand ? 0 : 1);
        return !boss.drawing || boss.deathTicks > 0 || waits || t < 3.0F ? -1 : t < 7.0F ? 0 : t < 10.5F ? 1 : 2;
    }

    private static double corner(double a, double b, double opposite)
    {
        return Math.acos(Math.max(-1.0D, Math.min(1.0D, (a * a + b * b - opposite * opposite) / (2.0D * a * b))));
    }

    private static float ramp(float t, float from, float to)
    {
        float k = MathHelper.clamp((t - from) / (to - from), 0.0F, 1.0F);
        return k * k * (3.0F - 2.0F * k);
    }

    /** Rises from a to b, stays until c, is gone at d. */
    private static float pulse(float t, float a, float b, float c, float d)
    {
        return ramp(t, a, b) * (1.0F - ramp(t, c, d));
    }

    private static float wave(float turns)
    {
        return MathHelper.sin(turns * 2.0F * PI);
    }
}
