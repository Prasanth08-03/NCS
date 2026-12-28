import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { Landing } from './landing/landing';
import { Signup } from './signup/signup';
import { Login } from './login/login';
import { VerifyEmail } from './verify-email/verify-email';
import { Home } from './user/home/home';
import { authGuard } from './shared/guard/auth-guard';
import { adminGuard } from './shared/guard/admin-guard';
import { ResetPassword } from './reset-password/reset-password';
import { ForgetPassword } from './forget-password/forget-password';
import { ChangePassword } from './shared/components/change-password/change-password';


const routes: Routes = [
  { path: '', component: Landing },
  { path: 'signup', component: Signup },
  { path: 'login', component: Login },
  {path :'forgot-password',component:ForgetPassword},
  {path:'reset-password',component:ResetPassword},
  { path: 'verify-email', component: VerifyEmail },
  {path:'change-password',component:ChangePassword},

  { path: 'home', component: Home, canActivate: [authGuard] },
  {
    path: 'admin',
    loadChildren: () => import('../app/admin/admin-module').then(m => m.AdminModule),
    canActivate: [adminGuard]
  },
  { path: '**', redirectTo: '' }

];


@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],

})
export class AppRoutingModule { }
