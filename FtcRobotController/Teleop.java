package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

/**
 * Basic Pedro Pathing TeleOp.
 *
 * Controls (gamepad1):
 *   Left stick up/down    -> forward / backward
 *   Left stick left/right -> strafe left / right
 *   D-pad up/down/left/right -> slow, precise forward / backward / left / right
 *   Right bumper (hold)   -> slow mode for stick driving
 *   Right stick X         -> turn (optional)
 */
@TeleOp(name = "Pedro TeleOp", group = "TeleOp",
public class PedroTeleOp extends OpMode {

    private Follower follower;

    private static final double DPAD_POWER = 0.4;
    private static final double SLOW_MULTIPLIER = 0.4;

    // Set true for robot-centric driving, false for field-centric
    private static final boolean ROBOT_CENTRIC = true;

    @Override
    public void init() {
        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(0, 0, 0));
        telemetry.addLine("Pedro TeleOp initialized");
        telemetry.update();
    }

    @Override
    public void start() {
        follower.startTeleopDrive();
    }

    @Override
    public void loop() {
        double forward = -gamepad1.left_stick_y;  // up = forward
        double strafe  = -gamepad1.left_stick_x;  // Pedro: +strafe is left
        double turn    = -gamepad1.right_stick_x; // Pedro: +turn is counter-clockwise

        // D-pad overrides for precise movement
        if (gamepad1.dpad_up)    forward =  DPAD_POWER;
        if (gamepad1.dpad_down)  forward = -DPAD_POWER;
        if (gamepad1.dpad_left)  strafe  =  DPAD_POWER;
        if (gamepad1.dpad_right) strafe  = -DPAD_POWER;

        // Slow mode
        if (gamepad1.right_bumper) {
            forward *= SLOW_MULTIPLIER;
            strafe  *= SLOW_MULTIPLIER;
            turn    *= SLOW_MULTIPLIER;
        }

        follower.setTeleOpDrive(forward, strafe, turn, ROBOT_CENTRIC);
        follower.update();

        Pose pose = follower.getPose();
        telemetry.addData("X", "%.2f", pose.getX());
        telemetry.addData("Y", "%.2f", pose.getY());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(pose.getHeading()));
        telemetry.update();
    }

    @Override
    public void stop() {
        follower.setTeleOpDrive(0, 0, 0, true);
    }
}