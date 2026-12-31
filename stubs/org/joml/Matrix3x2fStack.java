package org.joml;
public class Matrix3x2fStack extends Matrix3x2f { public Matrix3x2fStack pushMatrix(){return this;} public Matrix3x2fStack popMatrix(){x=y=0;s=1;return this;} }