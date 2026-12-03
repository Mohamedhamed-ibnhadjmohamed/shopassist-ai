import { Routes } from '@angular/router';
import { ChatComponent } from './chat/chat.component';
import { ProductsComponent } from './products/products.component';
import { CategoriesComponent } from './categories/categories.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'assistant' },
  { path: 'assistant', component: ChatComponent },
  { path: 'produits', component: ProductsComponent },
  { path: 'categories', component: CategoriesComponent },
  { path: '**', redirectTo: 'assistant' }
];
