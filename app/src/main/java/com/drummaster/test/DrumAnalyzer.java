package com.drummaster.test;
import java.util.*;
final class DrumAnalyzer {
 static final String[] NAMES={"스네어","킥","클로즈 하이햇","오픈 하이햇","하이탐","미들탐","플로어탐","왼쪽 심벌","오른쪽 심벌","라이드"};
 static final int LENGTH=4096, DIM=51;
 static final double[] WINDOW=new double[512]; static {for(int i=0;i<512;i++)WINDOW[i]=.5-.5*Math.cos(2*Math.PI*i/511);}
 final ArrayList<double[]>[] bank=new ArrayList[NAMES.length];
 DrumAnalyzer(){for(int i=0;i<bank.length;i++)bank[i]=new ArrayList<>();}
 static double[] features(short[] x){double[] out=new double[DIM]; int[] starts={0,512,1536}; int[] bands={1,3,5,8,12,18,26,38,54,76,108,150,205,256}; double base=0; int p=0;
 for(int st:starts){double[] e=new double[13];double rms=0;for(int i=0;i<512;i++)rms+=(double)x[st+i]*x[st+i];if(st==0)base=rms;for(int k=1;k<256;k++){double r=0,s=0,cr=1,ci=0,wr=Math.cos(2*Math.PI*k/512),wi=Math.sin(2*Math.PI*k/512);for(int i=0;i<512;i++){double v=x[st+i]*WINDOW[i];r+=v*cr;s+=v*ci;double nr=cr*wr-ci*wi;ci=cr*wi+ci*wr;cr=nr;}int b=0;while(b<12&&k>=bands[b+1])b++;e[b]+=r*r+s*s;}double sum=1;for(double v:e)sum+=v;for(double v:e)out[p++]=Math.log10(.0001+v/sum);out[p++]=Math.log10((rms+1)/(base+1));}
 for(int st:new int[]{512,1024,1536,2048,2560,3072,3584,0,256}){double e=0;for(int i=st;i<st+512;i++)e+=(double)x[i]*x[i];out[p++]=Math.log10((e+1)/(base+1));}return out;}
 synchronized int count(int i){return bank[i].size();}
 synchronized boolean ready(){for(int i=0;i<bank.length;i++)if(bank[i].size()<8)return false;return true;}
 synchronized void replace(int i,List<double[]> v){bank[i].clear();bank[i].addAll(v);}
 synchronized String classify(double[] a){if(!ready())return "미확인";double best=1e9,next=1e9;int idx=-1;for(int i=0;i<bank.length;i++){double[] ds=new double[bank[i].size()];int j=0;for(double[] b:bank[i]){double d=0;for(int k=0;k<DIM;k++){double z=a[k]-b[k]; double w=k<13?2.0:k<28?1.2:k<42?.8:.45; d+=w*z*z;}ds[j++]=d/DIM;}Arrays.sort(ds);double d=.55*ds[0]+.30*ds[1]+.15*ds[2];if(d<best){next=best;best=d;idx=i;}else next=Math.min(next,d);}return best>1.8||next-best<.025?"미확인":NAMES[idx];}
 // Early-spectrum matching preserves the existing 51-value training format.
 synchronized String classifyFast(double[] a){if(!ready())return "미확인";double best=1e9,next=1e9;int idx=-1;for(int i=0;i<bank.length;i++){double[] ds=new double[bank[i].size()];int j=0;for(double[] b:bank[i]){double d=0;for(int k=0;k<13;k++){double z=a[k]-b[k];d+=z*z;}ds[j++]=d/13;}Arrays.sort(ds);double d=.55*ds[0]+.30*ds[1]+.15*ds[2];if(d<best){next=best;best=d;idx=i;}else next=Math.min(next,d);}return best>1.8||next-best<.025?"미확인":NAMES[idx];}
 // Experimental two-source spectral mixture; return a pair only on substantial improvement.
 synchronized String classifyMix(double[] a){String single=classifyFast(a);if(!ready())return single;double[] obs=new double[13];for(int k=0;k<13;k++)obs[k]=Math.max(0,Math.pow(10,a[k])-.0001);double[][] means=new double[bank.length][13];double one=1e9;for(int i=0;i<bank.length;i++){for(double[] b:bank[i])for(int k=0;k<13;k++)means[i][k]+=Math.max(0,Math.pow(10,b[k])-.0001)/bank[i].size();one=Math.min(one,mixError(obs,means[i],means[i],1));}double best=1e9;int x=-1,y=-1;for(int i=0;i<bank.length;i++)for(int j=i+1;j<bank.length;j++)for(double w:new double[]{.25,.4,.5,.6,.75}){double d=mixError(obs,means[i],means[j],w);if(d<best){best=d;x=i;y=j;}}return x>=0&&one>.015&&best<one*.45&&best<.12?NAMES[x]+" + "+NAMES[y]:single;}
 static double mixError(double[] a,double[] b,double[] c,double w){double d=0;for(int k=0;k<13;k++){double z=Math.sqrt(a[k])-Math.sqrt(w*b[k]+(1-w)*c[k]);d+=z*z;}return d;}
 synchronized String encode(int i){StringBuilder s=new StringBuilder();for(double[] a:bank[i]){for(double v:a)s.append(v).append(',');s.append(';');}return s.toString();}
 synchronized void load(int i,String s){ArrayList<double[]> a=new ArrayList<>();try{for(String row:s.split(";")){String[] v=row.split(",");if(v.length!=DIM)continue;double[] d=new double[DIM];for(int j=0;j<DIM;j++){d[j]=Double.parseDouble(v[j]);if(!Double.isFinite(d[j]))throw new IllegalArgumentException();}a.add(d);}replace(i,a);}catch(Exception ignored){}}
}
