package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * Pedro Pathing TeleOp.
 *
 * Controls (gamepad1):
 *   Left stick Y (up/down)     -> Forward / Backward
 *   Left stick X (left/right)   -> Strafe Left / Right
 *   Right stick X (left/right)  -> Turn / Rotate Left / Right
 *   D-pad (up/down/left/right)  -> Precise slow movement
 *   Right Bumper (hold)         -> Slow mode
 */
@TeleOp(name = "Pedro TeleOp", group = "TeleOp")
public class PedroTeleOp extends OpMode {

    private Follower follower;

    private static final double DPAD_POWER = 0.4;
    private static final double SLOW_MULTIPLIER = 0.4;

    // Set true for robot-centric driving, false for field-centric
    private static final boolean ROBOT_CENTRIC = true;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        if (follower != null) {
            follower.setPose(new Pose(0, 0, 0));
        }
        telemetry.addLine("Pedro TeleOp initialized");
        telemetry.update();
    }

    @Override
    public void loop() {
        // Left stick Y: Forward/Backward
        double forward = -gamepad1.left_stick_y;

        // Left stick X: Strafe Left/Right
        double strafe = -gamepad1.left_stick_x;

        // Right stick X: Turn / Rotate
        double turn = -gamepad1.right_stick_x;

        // D-pad overrides for precise movement
        if (gamepad1.dpad_up)    forward =  DPAD_POWER;
        if (gamepad1.dpad_down)  forward = -DPAD_POWER;
        if (gamepad1.dpad_left)  strafe  =  DPAD_POWER;
        if (gamepad1.dpad_right) strafe  = -DPAD_POWER;

        // Slow mode when holding right bumper
        if (gamepad1.right_bumper) {
            forward *= SLOW_MULTIPLIER;
            strafe  *= SLOW_MULTIPLIER;
            turn    *= SLOW_MULTIPLIER;
        }

        if (follower != null) {
            if (follower.drivetrain != null) {
                follower.drivetrain.drive(new DrivePowers(forward, strafe, turn), ROBOT_CENTRIC);
            }
            follower.update();

            Pose pose = follower.pose();
            if (pose != null) {
                telemetry.addData("X", "%.2f", pose.x());
                telemetry.addData("Y", "%.2f", pose.y());
                telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(pose.heading()));
            }
        }
        telemetry.update();
    }

    @Override
    public void stop() {
        if (follower != null && follower.drivetrain != null) {
            follower.drivetrain.drive(new DrivePowers(0, 0, 0), true);
        }
    }
}
