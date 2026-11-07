function Dragon(c){
 const x=c.getContext('2d'),D={pose:'fly',dir:1},G='#5aa469',L='#d7e8a8',W='#3f7a52',K='#27412e';
 x.scale(2,2);
 const E=(a,b,rx,ry,r,f)=>{x.fillStyle=f;x.beginPath();x.ellipse(a,b,rx,ry,r||0,0,7);x.fill();};
 function seg(p,w0,w1,col){x.strokeStyle=col;x.lineCap='round';for(let i=0;i<p.length-1;i++){x.lineWidth=w0+(w1-w0)*i/Math.max(1,p.length-2);x.beginPath();x.moveTo(p[i][0],p[i][1]);x.lineTo(p[i+1][0],p[i+1][1]);x.stroke();}}
 function chain(px,py,a,n,l,f){const p=[[px,py]];for(let i=0;i<n;i++){a+=f(i);px+=Math.cos(a)*l;py+=Math.sin(a)*l;p.push([px,py]);}return p;}
 function wing(t,ph,col){x.save();x.translate(56,42);x.rotate(-.5+Math.sin(t*7+ph)*.7);x.fillStyle=col;x.beginPath();x.moveTo(0,0);x.quadraticCurveTo(-6,-26,12,-34);x.quadraticCurveTo(10,-22,22,-22);x.quadraticCurveTo(14,-14,20,-8);x.quadraticCurveTo(8,-8,0,0);x.fill();x.restore();}
 function head(px,py,a,sl){x.save();x.translate(px,py);x.rotate(a);E(4,0,9,6,0,G);E(12,2,6,4,0,L);E(12,2,6,4,0,G);E(5,-2,1.8,1.8,0,'#fff');
  if(sl){x.strokeStyle=K;x.lineWidth=1.3;x.beginPath();x.arc(5,-1.5,1.8,0,Math.PI);x.stroke();}else E(5.5,-2,.9,.9,0,K);
  x.strokeStyle=W;x.lineWidth=2;x.beginPath();x.moveTo(1,-5);x.lineTo(-6,-11);x.stroke();x.restore();}
 function fly(t){
  x.translate(0,Math.sin(t*3)*2);
  seg(chain(42,54,Math.PI,8,6.5,i=>Math.sin(t*3.2-i*.7)*.24),9,1.5,G);
  wing(t,0,W);seg([[52,60],[49,70]],5,4,W);seg([[68,60],[71,69]],5,4,W);
  E(60,52,24,13,Math.sin(t*3)*.05,G);E(62,58,17,6,0,L);wing(t,.7,'#4d9163');
  const n=chain(76,48,-.95,6,7,i=>Math.sin(t*2-i*.55)*.3+.07),h=n[6],g=n[5];
  seg(n,11,7,G);head(h[0],h[1],Math.atan2(h[1]-g[1],h[0]-g[0])+.75,0);}
 function sleep(t){
  const b=Math.sin(t*1.5)*1.3;
  seg([[40,66],[28,68],[20,61],[25,54],[35,55]],10,3,G);
  E(58,62,26,12+b*.4,0,G);E(58,68,18,4,0,L);E(56,55+b*.6,17,7,-.1,W);
  seg([[76,60],[82,68]],10,9,G);
  x.save();x.translate(0,0);head(86,68,.35,1);x.restore();
  x.fillStyle=K;x.font='bold 11px Georgia';
  for(let i=0;i<3;i++){const u=((t*.5+i/3)%1);x.globalAlpha=1-u;x.fillText('z',96+u*10+i*3,52-u*26);}x.globalAlpha=1;}
 (function loop(ms){x.setTransform(2,0,0,2,0,0);x.clearRect(0,0,120,90);x.save();
  if(D.dir<0){x.translate(120,0);x.scale(-1,1);}
  (D.pose=='sleep'?sleep:fly)(ms/1000);x.restore();requestAnimationFrame(loop);})(0);
 window.D=D;return D;}
