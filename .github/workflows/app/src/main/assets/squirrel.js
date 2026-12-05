function Squirrel(c){
 const x=c.getContext('2d'),im=new Image(),S={pose:'sharp',dir:1},FR={float:[0,12,8],jump:[12,1,1],sharp:[13,12,10]},N=320,CO=9;
 im.src='squirrel.png';
 (function loop(ms){const t=ms/1000,f=FR[S.pose],k=f[0]+Math.floor(t*f[2])%f[1];
  x.setTransform(1,0,0,1,0,0);x.clearRect(0,0,N,N);x.translate(N/2,N/2);
  if(S.pose=='float'){x.translate(0,Math.sin(t*2)*10-6);x.rotate(Math.sin(t*1.3)*.08);}
  else if(S.pose=='jump'){x.rotate(S.dir*.14);}
  else{x.translate(0,N/2);x.scale(1.03,.93+Math.sin(t*2)*.01);x.translate(0,-N/2);}
  x.translate(-N/2,-N/2);
  if(im.complete)x.drawImage(im,(k%CO)*N,Math.floor(k/CO)*N,N,N,0,0,N,N);
  requestAnimationFrame(loop);})(0);
 window.D=S;return S;}
