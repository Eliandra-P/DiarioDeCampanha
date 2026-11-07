function Squirrel(c){
 const x=c.getContext('2d'),im=new Image(),S={pose:'sharp',dir:1},FR={float:[0,6,5],jump:[6,1,1],sharp:[7,8,7]},N=256;
 im.src='squirrel.png';
 (function loop(ms){const t=ms/1000,f=FR[S.pose],k=f[0]+Math.floor(t*f[2])%f[1];
  x.setTransform(1,0,0,1,0,0);x.clearRect(0,0,N,N);x.translate(N/2,N/2);
  if(S.pose=='float'){x.translate(0,Math.sin(t*2)*9-6);x.rotate(Math.sin(t*1.3)*.12);}
  else if(S.pose=='jump'){x.rotate(S.dir*.16);}
  else{x.translate(0,N/2);x.scale(1.04,.9+Math.sin(t*2)*.01);x.translate(0,-N/2);}
  x.translate(-N/2,-N/2);
  if(im.complete)x.drawImage(im,k*N,0,N,N,0,0,N,N);
  requestAnimationFrame(loop);})(0);
 window.D=S;return S;}
