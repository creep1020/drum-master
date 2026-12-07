package com.drummaster.test;
final class DrumAnalyzer {
 static final String[] NAMES={"스네어","킥","하이햇","하이탐","크래시"};
 static final int[] F={125,250,375,500,750,1000,1500,2000,3000,4000,5500,7000};
 static final double[][] T={{0.000773329,0.999722492,0.010950783,0.009405222,0.004082707,0.006640730,0.004892137,0.002300337,0.002228233,0.000112098,0.000043724,0.000030903},{0.496323092,0.629081898,0.573887969,0.096347500,0.014602684,0.012933005,0.051682260,0.028172750,0.083207173,0.051758092,0.006057746,0.000036406},{0.553727244,0.560577948,0.223447071,0.313143449,0.131388401,0.072683841,0.048032040,0.019136400,0.044628460,0.064605976,0.162702834,0.015007521},{0.071794902,0.698724526,0.625481717,0.288849591,0.052731686,0.074308406,0.116941263,0.007946729,0.089645202,0.011796595,0.002833277,0.000710889},{0.026950896,0.547212506,0.208849964,0.786923045,0.054521758,0.093179712,0.107613061,0.005873131,0.033464954,0.038098150,0.000186221,0.000092162}};
 static final double[][] C=new double[12][512], S=new double[12][512];
 static {for(int k=0;k<12;k++)for(int i=0;i<512;i++){double w=.5-.5*Math.cos(2*Math.PI*i/511); C[k][i]=w*Math.cos(2*Math.PI*F[k]*i/16000); S[k][i]=w*Math.sin(2*Math.PI*F[k]*i/16000);}}
 static String classify(short[] x){double[] a=new double[12];double max=0,norm=0;for(int k=0;k<12;k++){double r=0,s=0;for(int i=0;i<512;i++){r+=x[i]*C[k][i];s+=x[i]*S[k][i];}a[k]=r*r+s*s;max=Math.max(max,a[k]);}if(max==0)return "미확인";for(int k=0;k<12;k++){a[k]=Math.log1p(100*a[k]/max);norm+=a[k]*a[k];}double best=1e9,next=1e9;int idx=0;for(int j=0;j<T.length;j++){double d=0;for(int k=0;k<12;k++)d+=Math.pow(a[k]/Math.sqrt(norm)-T[j][k],2);if(d<best){next=best;best=d;idx=j;}else next=Math.min(next,d);}return best>.35||next-best<.008?"미확인":NAMES[idx];}
}
