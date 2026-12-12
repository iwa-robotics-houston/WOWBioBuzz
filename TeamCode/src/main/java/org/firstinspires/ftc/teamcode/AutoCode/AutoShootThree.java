package org.firstinspires.ftc.teamcode.AutoCode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "AutoShootThree")
public class AutoShootThree extends LinearOpMode {

    private DcMotor leftMotor, rightMotor;
    private DcMotorEx topMotor, botMotor, passThrough, intake;
    private DcMotorEx passUp;

    // drive which has the same numbers as 2feet auto
    static final double TICKS_PER_REV = 28 * 13.7;
    static final double WHEEL_DIAMETER_IN = 3.5;
    static final double TRACK_WIDTH_IN = 16.0;     // tune this until the turn is a clean 90 degrees
    static final double DRIVE_POWER = 0.4;
    static final double TURN_DEGREES = 90;         // positive = turn left, negative = turn right
    static final double DRIVE_INCHES = 24;         // 2 feet; basically reusing the 2feet code with extra steps

    // false = spin in place (both sides move), true = pivot around one wheel
    static final boolean PIVOT_TURN = false;

    static final double TICKS_PER_INCH = TICKS_PER_REV / (Math.PI * WHEEL_DIAMETER_IN);

    // LAUNCHER (same numbers as RedOpMode)
    static final int LAUNCH_VELOCITY = 980;
    // NEW: which way each launcher wheel spins. Flip a 1 to -1 (or -1 to 1) to reverse that wheel.
    static final int TOP_SIGN = -1;                // CHANGED: was 1
    static final int BOTTOM_SIGN = 1;              // CHANGED: was -1
    static final double SPINUP_TIMEOUT_SEC = 3.0;  // max time to wait for the wheels to get up to speed
    static final double FEED_SECONDS = 4.0;        // how long to feed the 3 balls (tune this)
    static final double INTAKE_POWER = -1.0;
    static final double PASS_THROUGH_POWER = 0.8;
    static final double PASS_UP_POWER = 1.0;
    // ---------------------------------------------------------

    @Override
    public void runOpMode() {
        leftMotor = hardwareMap.get(DcMotor.class, "leftDrive");
        rightMotor = hardwareMap.get(DcMotor.class, "rightDrive");
        topMotor = hardwareMap.get(DcMotorEx.class, "topMotor");
        botMotor = hardwareMap.get(DcMotorEx.class, "bottomMotor");
        passThrough = hardwareMap.get(DcMotorEx.class, "passThrough");
        passUp = hardwareMap.get(DcMotorEx.class, "passUpMotor");
        intake = hardwareMap.get(DcMotorEx.class, "intake");

        leftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        rightMotor.setDirection(DcMotorSimple.Direction.FORWARD);

        leftMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        topMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        botMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        passThrough.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        passThrough.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        passUp.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // same setup the TeleOp gets from DriveTrain.init
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        intake.setDirection(DcMotorSimple.Direction.REVERSE);

        waitForStart();

        // 1. forward 2 feet
        moveInches(DRIVE_INCHES, DRIVE_INCHES);

        // start the launcher wheels now so they're at speed after the turn
        startLauncher();                                   // CHANGED: uses the new method

        // 2. turn 90 degrees
        turn(TURN_DEGREES);

        // 3. shoot the 3 balls
        shoot();

        // 4. turn back the other way
        turn(-TURN_DEGREES);

        // 5. we are back where we started
        moveInches(-DRIVE_INCHES, -DRIVE_INCHES);
    }

    // NEW: one place that sets the launcher wheel directions
    private void startLauncher() {
        topMotor.setVelocity(TOP_SIGN * LAUNCH_VELOCITY);
        botMotor.setVelocity(BOTTOM_SIGN * LAUNCH_VELOCITY);
    }

    // positive degrees = left turn, negative = right turn
    private void turn(double degrees) {
        double angle = Math.abs(degrees);

        if (PIVOT_TURN) {
            // one wheel stays still, the other drives along a bigger circle
            double arcInches = 2 * Math.PI * TRACK_WIDTH_IN * angle / 360.0;
            if (degrees > 0) {
                moveInches(0, arcInches);   // left turn: right wheel drives
            } else {
                moveInches(arcInches, 0);   // right turn: left wheel drives
            }
        } else {
            // spin in place: left and right wheels go opposite ways
            double arcInches = Math.PI * TRACK_WIDTH_IN * angle / 360.0;
            if (degrees > 0) {
                moveInches(-arcInches, arcInches);   // left turn
            } else {
                moveInches(arcInches, -arcInches);   // right turn
            }
        }
    }

    private void shoot() {
        startLauncher();                                   // CHANGED: uses the new method

        // wait until both wheels are close to full speed or it gives up
        ElapsedTime spinTimer = new ElapsedTime();
        while (opModeIsActive() && spinTimer.seconds() < SPINUP_TIMEOUT_SEC
                && (Math.abs(topMotor.getVelocity()) < 0.95 * LAUNCH_VELOCITY
                || Math.abs(botMotor.getVelocity()) < 0.95 * LAUNCH_VELOCITY)) {
            telemetry.addData("Top velocity", topMotor.getVelocity());
            telemetry.addData("Bottom velocity", botMotor.getVelocity());
            telemetry.update();
        }

        // feed the balls up into the launcher (same as the TeleOp shoot macro)
        intake.setPower(INTAKE_POWER);
        passThrough.setPower(PASS_THROUGH_POWER);
        passUp.setPower(PASS_UP_POWER);

        ElapsedTime feedTimer = new ElapsedTime();
        while (opModeIsActive() && feedTimer.seconds() < FEED_SECONDS) {
            telemetry.addData("Feeding", feedTimer.seconds());
            telemetry.addData("Top velocity", topMotor.getVelocity());
            telemetry.addData("Bottom velocity", botMotor.getVelocity());
            telemetry.update();
        }

        // stop everything
        intake.setPower(0);
        passThrough.setPower(0);
        passUp.setPower(0);
        topMotor.setVelocity(0);
        botMotor.setVelocity(0);
    }

    private void moveInches(double leftInches, double rightInches) {
        leftMotor.setTargetPosition(leftMotor.getCurrentPosition() + (int) (leftInches * TICKS_PER_INCH));
        rightMotor.setTargetPosition(rightMotor.getCurrentPosition() + (int) (rightInches * TICKS_PER_INCH));

        leftMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        rightMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        leftMotor.setPower(DRIVE_POWER);
        rightMotor.setPower(DRIVE_POWER);

        while (opModeIsActive() && (leftMotor.isBusy() || rightMotor.isBusy())) {
            telemetry.addData("Left", leftMotor.getCurrentPosition());
            telemetry.addData("Right", rightMotor.getCurrentPosition());
            telemetry.update();
        }

        leftMotor.setPower(0);
        rightMotor.setPower(0);
    }
}