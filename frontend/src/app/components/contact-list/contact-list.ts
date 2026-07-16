import { Component, input } from '@angular/core';
import { CommonModule } from '@angular/common';

import { Contact } from '../../models/contact';

@Component({
  selector: 'app-contact-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './contact-list.html',
  styleUrl: './contact-list.css',
})
export class ContactListComponent {
  readonly contacts = input.required<Contact[]>();
  readonly isLoading = input(false);
}
