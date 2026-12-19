package hu.blatantep;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class Predictor {
    private static final double GRAVITY = 0.03;
    private static final double DRAG = 0.99;
    private static final double SPEED = 1.5;

    /** Megjósolja, hol csapódik be a másik játékos ender pearlje. */
    public static Vec3d landing(World world, Vec3d pos, Vec3d vel, Entity ctxEntity) {
        for (int t = 0; t < 400; t++) {
            Vec3d next = pos.add(vel);
            var hit = world.raycast(new RaycastContext(pos, next,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, ctxEntity));
            if (hit.getType() != HitResult.Type.MISS) return hit.getPos();
            pos = next;
            vel = vel.multiply(DRAG).add(0, -GRAVITY, 0);
            if (pos.y < world.getBottomY() - 10) return null;
        }
        return null;
    }

    /** Visszaad {yaw, pitch, hiba}: milyen szögben dobjuk a saját pearlünket, hogy a célpontot találja. */
    public static float[] solve(ClientPlayerEntity p, Vec3d target) {
        Vec3d start = new Vec3d(p.getX(), p.getEyeY() - 0.1, p.getZ());
        double dx = target.x - start.x, dz = target.z - start.z;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));

        Vec3d pv = p.getVelocity();
        double pvy = p.isOnGround() ? 0 : pv.y;

        float bestPitch = 0;
        double bestErr = Double.MAX_VALUE;

        for (float pitch = 30f; pitch >= -89f; pitch -= 0.25f) {
            double yawR = Math.toRadians(yaw), pitchR = Math.toRadians(pitch);
            double dirX = -Math.sin(yawR) * Math.cos(pitchR);
            double dirY = -Math.sin(pitchR);
            double dirZ = Math.cos(yawR) * Math.cos(pitchR);

            Vec3d pos = start;
            Vec3d vel = new Vec3d(dirX * SPEED + pv.x, dirY * SPEED + pvy, dirZ * SPEED + pv.z);
            double min = Double.MAX_VALUE;

            for (int t = 0; t < 200; t++) {
                pos = pos.add(vel);
                vel = vel.multiply(DRAG).add(0, -GRAVITY, 0);
                double d = pos.distanceTo(target);
                if (d < min) min = d;
                if (vel.y < 0 && pos.y < target.y - 4) break;
            }
            if (min < bestErr) {
                bestErr = min;
                bestPitch = pitch;
            }
        }
        return new float[]{yaw, bestPitch, (float) bestErr};
    }
}
