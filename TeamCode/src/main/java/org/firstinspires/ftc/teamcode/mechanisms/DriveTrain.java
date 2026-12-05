package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;


public class DriveTrain {

    private DcMotor leftMotor, rightMotor, intakeMotor;
//    private DcMotor passupMotor;

    public void init(HardwareMap hwMap) {
        leftMotor = hwMap.get(DcMotor.class, "leftDrive");
        rightMotor = hwMap.get(DcMotor.class, "rightDrive");
        intakeMotor = hwMap.get(DcMotor.class, "intake");
//        passupMotor = hwMap.get(DcMotor.class, "passup");


        leftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        leftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
//        passupMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);


//        servo = hwMap.get(Servo.class, "_servo");
    }

    public void drive(double throttle, double spin) {

        double leftPower = throttle + spin;
        double rightPower = throttle - spin;

        double largest = Math.max(Math.abs(leftPower), Math.abs(rightPower));

        if (largest > .85) {
            leftPower /= largest;
            rightPower /= largest;
        }

        leftMotor.setPower(leftPower);
        rightMotor.setPower(rightPower);

    }


    public void intake(double getstuff) {
        intakeMotor.setPower(getstuff*.5);

    }

//    public void passUp(double passpower) {
//        passupMotor.setPower(passpower);
//
//    }


    public void tankdrive(double leftPower, double rightPower) {

        leftMotor.setPower(leftPower);
        rightMotor.setPower(rightPower);
    }
}