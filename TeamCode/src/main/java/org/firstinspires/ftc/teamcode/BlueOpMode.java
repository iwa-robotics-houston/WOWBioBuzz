package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.LauncherTest.LauncherUtils;
import org.firstinspires.ftc.teamcode.mechanisms.DriveTrain;
import org.firstinspires.ftc.teamcode.mechanisms.Limelight;
import org.firstinspires.ftc.teamcode.mechanisms.ServoAprilTag;
import org.firstinspires.ftc.teamcode.mechanisms.Turret;   // NEW

//import org.firstinspires.ftc.robotcore.external.hardware.camera.CameraCompatibilityManager;
//import org.opencv.imgproc.Imgproc;
//import org.opencv.imgproc.Moments;
//import org.openftc.easyopencv.OpenCvCamera;
//import org.openftc.easyopencv.OpenCvCameraFactory;
//import org.openftc.easyopencv.OpenCvCameraRotation;
//import org.openftc.easyopencv.OpenCvPipeline;
//import com.acmerobotics.dashboard.FtcDashboard;
//import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;

@TeleOp
public class BlueOpMode extends OpMode {

    Limelight limelight;
    ServoAprilTag pulley = new ServoAprilTag();
    //this is just the pulley, can fix later

    DriveTrain drive = new DriveTrain();

    Turret turret = new Turret();                 // NEW

    GoBildaPinpointDriver imu;

    DcMotorEx intake;

    DcMotorEx passThrough;                        // CHANGED: was a CRServo, now a motor
    CRServo passUp;

    double lateral, axial;
    double tx, ty, ta;
    double servo_pos = 0.50;
    double f = 13.9;
    double p = 150;
    private VoltageSensor myControlHubVoltageSensor;
    int newVelocity = 0;
    double adj_motor_ratio = 0.75;

    String currentSide = "not selected";
    DcMotorEx topMotor, botMotor, passupMotor;

    LauncherUtils launcher = new LauncherUtils();

    PIDFCoefficients motCoefficients = new PIDFCoefficients(150, 0, 0, 13.6);

    double distanceToGoalInches;

    @Override
    public void init() {

        //HELLO PLEASE READ ME!!!
        //This code is being used as the framework for a BLUE teleop, therefore a seperate
        //teleop must also be created for RED when we have implemented turret in this one
        // --Carys

        drive.init(hardwareMap);
        launcher.init(hardwareMap);
        topMotor = hardwareMap.get(DcMotorEx.class, "topMotor");
        botMotor = hardwareMap.get(DcMotorEx.class, "bottomMotor");


        topMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, motCoefficients);
        botMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, motCoefficients);


        botMotor.setPositionPIDFCoefficients(5.0);

        telemetry.setMsTransmissionInterval(11);

        pulley.init(hardwareMap);
        pulley.servoStop();

        limelight = new Limelight();
        limelight.initLimelight(hardwareMap);

        turret.init(hardwareMap);                 // NEW
        intake = hardwareMap.get(DcMotorEx.class, "intake");

        // CHANGED: passthrough is now a motor named "passThrough" (capital T)
        passThrough = hardwareMap.get(DcMotorEx.class, "passThrough");
        passThrough.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        passThrough.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        passupMotor = hardwareMap.get(DcMotorEx.class, "passUpMotor");
        //passupMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        passupMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        imu = hardwareMap.get(GoBildaPinpointDriver.class, "imu");

//
    }

    public void start() {
        //limelight.start();
        //limelight.startTracking();
    }


    @Override
    public void loop() {
        axial = gamepad1.left_stick_y;
        lateral = -gamepad1.right_stick_x;
        //intake = gamepad2.right_stick_y;

        drive.drive(axial, lateral);
        imu.update();

        telemetry.addData("axial: ", axial);
        telemetry.addData("lateral: ", lateral);

        if (gamepad2.left_trigger > 0.0) {
            intake.setPower(-1);
        } else if (gamepad2.right_trigger > 0.0)  {
            intake.setPower(1);
        } else {
            intake.setPower(0);
        }

        if (gamepad2.left_stick_y > 0.5) {
            pulley.servoSpinForward();
        } else if (gamepad2.left_stick_y < -0.5)  {
            pulley.servoSpinBackward();
        } else {
            pulley.servoStop();
        }
        //cameraServo.setServo(servo_pos);

        //pass-through & pass-up
        //can be combined together or combined with launcher
        // CHANGED: same buttons, now driving a motor
        if (gamepad2.dpad_up) {
            passThrough.setPower(.8);
        } else if (gamepad2.dpad_down) {
            passThrough.setPower(-.8);
        } else {
            passThrough.setPower(0);
        }


        if (gamepad2.dpad_right) {
            passupMotor.setPower(.6);
        } else if (gamepad2.dpad_left) {
            passupMotor.setPower(-.6);
        } else {
            passupMotor.setPower(0);
        }

        /*
        // NEW: turret. gamepad2 right stick left/right aims, left bumper recenters
        turret.aim(gamepad2.right_stick_x);
        if (gamepad2.left_bumper) {
            turret.center();
        }
        turret.update();
        telemetry.addData("Turret pos: ", turret.getPosition());
        telemetry.addData("Turret target: ", turret.getTarget());
*/

        if (gamepad2.yWasPressed()) {
            newVelocity = 940;
            topMotor.setVelocity(newVelocity);
            botMotor.setVelocity(-newVelocity);
        } else if (gamepad2.aWasPressed()) {
            newVelocity = 0;
            topMotor.setVelocity(newVelocity);
            botMotor.setVelocity(-newVelocity);
        } else if (gamepad2.bWasPressed()) {
            newVelocity = (newVelocity + 28);
            topMotor.setVelocity(newVelocity);
            botMotor.setVelocity(-newVelocity);
        } else if (gamepad2.xWasPressed()) {
            newVelocity = (newVelocity - 28);
            topMotor.setVelocity(newVelocity);
            botMotor.setVelocity(-newVelocity);
        }

        telemetry.addData("Target velocity: ", newVelocity);
        telemetry.addData("Bottom velocity: ", botMotor.getVelocity());
        telemetry.addData("Top velocity: ", topMotor.getVelocity());
        telemetry.addData("Pass velocity: ", passupMotor.getVelocity());

        //Button for drivers, can switch when hive tips so turret can swap sides
        if (gamepad1.aWasReleased())
        {
            limelight.pipelineSwitch(0);
            currentSide = "I'm looking at the BLUE FLOWER (AUDIENCE) side!";
            //telemetry.addLine("I'm looking at the BLUE FLOWER side!");
        }
        else if (gamepad1.bWasReleased())
        {
            limelight.pipelineSwitch(2);
            currentSide = "I'm looking at the BLUE OPPOSITE (NO FLOWER)  side!";
            //telemetry.addLine("I'm looking at the BLUE OPPOSITE side!");
        }

        telemetry.addLine(currentSide);
        telemetry.addData("This is my Tx", limelight.getTx());
        //this is straight up last season's code, was hoping to use skeleton

        limelight.updateLimelight();
        limelight.scanHive();
        if (limelight.resultWorks() && limelight.getTx() > 5)
        {
            turret.update2(-.3);
        }
        else if (limelight.resultWorks() && limelight.getTx() < -5)
        {
            turret.update2(.3);
        }
        else
        {
            turret.update2(0);
        }

        double velocityCheck = Math.abs(botMotor.getVelocity() - newVelocity);
        telemetry.addData("Velocity check: ", velocityCheck);
        if (gamepad2.rightBumperWasPressed() && velocityCheck < 50) {
            //topMotor.setVelocity(newVelocity);
            //botMotor.setVelocity(newVelocity);
            telemetry.addLine("I'm shooting!");
            // check velocity
            //if (Math.abs(botMotor.getVelocity() - newVelocity) < 50) {

                // start intake
                intake.setPower(-1);

                passThrough.setPower(.8);

                passupMotor.setPower(.6);
            //}
        }
    }
}