package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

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
 *   Right Bumper (hold)        -> Hold to OPEN gateServo (0.7), release to CLOSE (0.4)
 *   Button A (press)            -> Toggle Forward Intake ON / OFF
 *   Button B (press)            -> Toggle Reverse Intake ON / OFF
 *   Button Y (press)            -> Toggle flyWheel1 ON (~700 RPM) / OFF
 *   Button X (press)            -> Toggle shifterServo OPEN (0.25) / CLOSED (0.95)
 */
@TeleOp(name = "Pedro TeleOp", group = "TeleOp")
public class PedroTeleOp extends OpMode {

    private Follower follower;

    // Flywheel 1 motor (Reduced power for ~700 RPM target speed)
    private DcMotorEx flyWheel1;
    private boolean flyWheel1On = false;
    private boolean lastGamepad1Y = false;
    private static final double FLYWHEEL_POWER = 0.45;

    // Intake motor & control state
    private DcMotorEx intake;
    private enum IntakeMode {
        OFF(0.0),
        FORWARD(1.0),   // Button A
        REVERSE(-1.0);  // Button B

        final double power;
        IntakeMode(double power) {
            this.power = power;
        }
    }
    private IntakeMode intakeMode = IntakeMode.OFF;
    private boolean lastGamepad1A = false;
    private boolean lastGamepad1B = false;

    // Shifter Servo
    private Servo shifterServo;
    private static final double SHIFTER_OPEN_POS = 0.25;
    private static final double SHIFTER_CLOSED_POS = 0.95;
    private boolean shifterOpen = false;
    private boolean lastGamepad1X = false;

    // Gate Servo
    private Servo gateServo;
    private static final double GATE_OPEN_POS = 0.7;
    private static final double GATE_CLOSED_POS = 0.4;

    // Set true for robot-centric driving, false for field-centric
    private static final boolean ROBOT_CENTRIC = true;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        if (follower != null) {
            follower.setPose(new Pose(0, 0, 0));
        }

        try {
            intake = hardwareMap.get(DcMotorEx.class, "intake");
            intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        } catch (Exception e) {
            telemetry.addData("Warning", "Intake motor 'intake' not found in Hardware Map");
        }

        try {
            flyWheel1 = hardwareMap.get(DcMotorEx.class, "flyWheel1");
            flyWheel1.setDirection(DcMotorSimple.Direction.FORWARD); // Clockwise
            flyWheel1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            flyWheel1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            flyWheel1.setPower(0);
        } catch (Exception e) {
            telemetry.addData("Warning", "Flywheel motor 'flyWheel1' not found in Hardware Map");
        }

        try {
            shifterServo = hardwareMap.get(Servo.class, "shifterServo");
            shifterServo.setPosition(SHIFTER_CLOSED_POS);
        } catch (Exception e) {
            telemetry.addData("Warning", "Servo 'shifterServo' not found in Hardware Map");
        }

        try {
            gateServo = hardwareMap.get(Servo.class, "gateServo");
            gateServo.setPosition(GATE_CLOSED_POS);
        } catch (Exception e) {
            telemetry.addData("Warning", "Servo 'gateServo' not found in Hardware Map");
        }

        telemetry.addLine("Pedro TeleOp initialized");
        telemetry.update();
    }

    @Override
    public void start() {
        flyWheel1On = false;
        if (flyWheel1 != null) {
            flyWheel1.setPower(0);
        }
    }

    @Override
    public void loop() {
        // Left stick Y: Forward/Backward
        double forward = -gamepad1.left_stick_y;

        // Left stick X: Strafe Left/Right
        double strafe = -gamepad1.left_stick_x;

        // Right stick X: Turn / Rotate
        double turn = -gamepad1.right_stick_x;

        // Gate Servo Hold Control (Gamepad 1 Right Bumper: hold = OPEN, release = CLOSED)
        if (gateServo != null) {
            gateServo.setPosition(gamepad1.right_bumper ? GATE_OPEN_POS : GATE_CLOSED_POS);
        }

        // Intake Controls (Gamepad 1 'A' for Forward, 'B' for Reverse)
        boolean currentGamepad1A = gamepad1.a;
        boolean currentGamepad1B = gamepad1.b;

        if (currentGamepad1A && !lastGamepad1A) {
            intakeMode = (intakeMode == IntakeMode.FORWARD) ? IntakeMode.OFF : IntakeMode.FORWARD;
        }
        if (currentGamepad1B && !lastGamepad1B) {
            intakeMode = (intakeMode == IntakeMode.REVERSE) ? IntakeMode.OFF : IntakeMode.REVERSE;
        }
        lastGamepad1A = currentGamepad1A;
        lastGamepad1B = currentGamepad1B;

        if (intake != null) {
            intake.setPower(intakeMode.power);
        }

        // Flywheel 1 Toggle Control (Gamepad 1 'Y')
        boolean currentGamepad1Y = gamepad1.y;
        if (currentGamepad1Y && !lastGamepad1Y) {
            flyWheel1On = !flyWheel1On;
        }
        lastGamepad1Y = currentGamepad1Y;

        if (flyWheel1 != null) {
            flyWheel1.setPower(flyWheel1On ? FLYWHEEL_POWER : 0.0);
        }

        // Shifter Servo Toggle Control (Gamepad 1 'X')
        boolean currentGamepad1X = gamepad1.x;
        if (currentGamepad1X && !lastGamepad1X) {
            shifterOpen = !shifterOpen;
        }
        lastGamepad1X = currentGamepad1X;

        if (shifterServo != null) {
            shifterServo.setPosition(shifterOpen ? SHIFTER_OPEN_POS : SHIFTER_CLOSED_POS);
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

        // Telemetry status
        telemetry.addData("Intake Status", intakeMode.name());
        telemetry.addData("flyWheel1 Status", flyWheel1On ? "ON (~700 RPM / 45%)" : "OFF");
        telemetry.addData("shifterServo", shifterOpen ? "OPEN (0.25)" : "CLOSED (0.95)");
        telemetry.addData("gateServo", gamepad1.right_bumper ? "OPEN (0.7)" : "CLOSED (0.4)");

        telemetry.update();
    }

    @Override
    public void stop() {
        if (follower != null && follower.drivetrain != null) {
            follower.drivetrain.drive(new DrivePowers(0, 0, 0), true);
        }
        if (intake != null) {
            intake.setPower(0);
        }
        if (flyWheel1 != null) {
            flyWheel1.setPower(0);
        }
    }
}
